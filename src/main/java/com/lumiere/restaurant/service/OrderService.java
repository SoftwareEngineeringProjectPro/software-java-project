package com.lumiere.restaurant.service;

import com.lumiere.restaurant.domain.dao.MenuItemDao;
import com.lumiere.restaurant.domain.dao.OrderDao;
import com.lumiere.restaurant.domain.dao.QrSessionDao;
import com.lumiere.restaurant.domain.dao.TableDao;
import com.lumiere.restaurant.domain.entity.*;
import com.lumiere.restaurant.domain.enums.OrderStatus;
import com.lumiere.restaurant.domain.enums.TableStatus;
import com.lumiere.restaurant.dto.CartDto;
import com.lumiere.restaurant.dto.OrderItemDto;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Business service for order lifecycle management.
 *
 * <p>Handles order creation from cart, status transitions (with validation
 * via the {@code canTransitionTo} contract on {@link Order}), and revenue calculations.
 *
 * <p>VAT rate: 10% applied to all orders.
 */
@Service
@Transactional(readOnly = true)
public class OrderService extends AbstractCrudService<Order> {

    private static final BigDecimal VAT_RATE = new BigDecimal("0.10");

    private final OrderDao orderDao;
    private final MenuItemDao menuItemDao;
    private final QrSessionDao qrSessionDao;
    private final TableDao tableDao;

    public OrderService(OrderDao orderDao, MenuItemDao menuItemDao,
                        QrSessionDao qrSessionDao, TableDao tableDao) {
        this.orderDao = orderDao;
        this.menuItemDao = menuItemDao;
        this.qrSessionDao = qrSessionDao;
        this.tableDao = tableDao;
    }

    @Override
    @Transactional
    public Order save(Order order) {
        return orderDao.save(order);
    }

    @Override
    public Optional<Order> findById(UUID id) {
        return orderDao.findById(id);
    }

    @Override
    public List<Order> findAll() {
        return orderDao.findAll();
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        orderDao.delete(id);
    }

    /**
     * Places an order from the customer's cart.
     *
     * <p>Business rules:
     * <ol>
     *   <li>Validates the QR session token</li>
     *   <li>Validates each item is still available</li>
     *   <li>Calculates subtotal + 10% VAT for total</li>
     *   <li>Updates the table status to OCCUPIED/PREPARING</li>
     * </ol>
     *
     * @param sessionToken the QR session token from the customer's URL
     * @param cart         the customer's cart DTO
     * @param notes        optional order notes
     * @return the created order
     */
    @Transactional
    public Order placeOrder(String sessionToken, CartDto cart, String notes) {
        QrSession session = qrSessionDao.findActiveByToken(sessionToken)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired QR session"));

        if (!session.isValid()) {
            throw new IllegalArgumentException("QR session has expired");
        }

        RestaurantTable table = session.getTable();
        Order order = new Order(table, session);
        order.setNotes(notes);

        BigDecimal subtotal = BigDecimal.ZERO;

        for (OrderItemDto itemDto : cart.getItems()) {
            MenuItem menuItem = menuItemDao.findById(itemDto.getMenuItemId())
                    .orElseThrow(() -> new EntityNotFoundException("Menu item not found: " + itemDto.getMenuItemId()));

            if (!menuItem.isAvailable()) {
                throw new IllegalStateException("Item is no longer available: " + menuItem.getName());
            }

            BigDecimal surcharge = itemDto.getExtrasSurcharge() != null
                    ? itemDto.getExtrasSurcharge() : BigDecimal.ZERO;
            BigDecimal unitPrice = menuItem.getPrice().add(surcharge);
            OrderItem orderItem = new OrderItem(order, menuItem, itemDto.getQuantity(), unitPrice);
            // Store extras as notes so kitchen/waiter can see them
            String extrasLabel = itemDto.getExtrasLabel();
            if (extrasLabel != null && !extrasLabel.isBlank()) {
                orderItem.setNotes("Ekstralar: " + extrasLabel);
            } else {
                orderItem.setNotes(itemDto.getNotes());
            }
            order.addItem(orderItem);
            subtotal = subtotal.add(orderItem.getSubtotal());
        }

        // Calculate total with VAT
        BigDecimal vat = subtotal.multiply(VAT_RATE).setScale(2, RoundingMode.HALF_UP);
        order.setTotalAmount(subtotal.add(vat).setScale(2, RoundingMode.HALF_UP));

        Order saved = orderDao.save(order);

        // Update table status to OCCUPIED (order is pending, awaiting kitchen approval)
        if (table.getStatus() == TableStatus.EMPTY) {
            table.setStatus(TableStatus.OCCUPIED);
        }
        tableDao.save(table);

        return saved;
    }

    /**
     * Transitions an order to a new status, validating the transition first.
     *
     * @param orderId   the order UUID
     * @param newStatus the target status
     * @throws IllegalStateException if the transition is not allowed
     */
    @Transactional
    public Order updateStatus(UUID orderId, OrderStatus newStatus) {
        Order order = findByIdOrThrow(orderId);
        if (!order.canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                    "Cannot transition order from " + order.getStatus() + " to " + newStatus);
        }
        order.setStatus(newStatus);

        // Sync table status with order status
        RestaurantTable table = order.getTable();
        if (table != null) {
            if (newStatus == OrderStatus.PREPARING) {
                table.setStatus(TableStatus.PREPARING);
                tableDao.save(table);
            } else if (newStatus == OrderStatus.READY) {
                table.setStatus(TableStatus.READY);
                tableDao.save(table);
            } else if (newStatus == OrderStatus.SERVED) {
                table.setStatus(TableStatus.PAYMENT);
                tableDao.save(table);
            }
        }

        return orderDao.save(order);
    }

    /**
     * Partially advances selected quantities of order items to {@code targetStatus}.
     *
     * <p>For each item, the requested qty advances to {@code targetStatus}.
     * Any remaining qty is kept in a split order that retains the original status
     * (so a PREPARING order never shows back up as PENDING after a partial advance).
     * If all items are fully selected, the whole order advances without splitting.
     *
     * @param orderId      the order to advance
     * @param itemQtys     map of OrderItem UUID → quantity to advance now
     * @param targetStatus PREPARING or READY or SERVED
     */
    @Transactional
    public Order partialStatusChange(UUID orderId, Map<UUID, Integer> itemQtys, OrderStatus targetStatus) {
        Order order = findByIdOrThrow(orderId);
        OrderStatus originalStatus = order.getStatus();

        // Clamp requested qty to actual item qty; filter out zeros
        Map<UUID, Integer> clamped = new HashMap<>();
        for (OrderItem item : order.getItems()) {
            int requested = itemQtys.getOrDefault(item.getId(), 0);
            if (requested > 0) clamped.put(item.getId(), Math.min(requested, item.getQuantity()));
        }

        if (clamped.isEmpty()) return order;

        // Check if everything is fully covered → simple whole-order advance
        boolean allFull = order.getItems().stream()
                .allMatch(i -> clamped.getOrDefault(i.getId(), 0) >= i.getQuantity());
        if (allFull) {
            return updateStatus(orderId, targetStatus);
        }

        // Build a split order for the items/quantities that are NOT advancing
        Order splitOrder = new Order(order.getTable(), order.getSession());
        splitOrder.setNotes(order.getNotes());

        for (OrderItem item : new ArrayList<>(order.getItems())) {
            int qtyAdvance = clamped.getOrDefault(item.getId(), 0);
            int qtyRemain  = item.getQuantity() - qtyAdvance;

            if (qtyAdvance == 0) {
                // Entire item moves to the split (stays at original status)
                order.getItems().remove(item);
                OrderItem copy = new OrderItem(splitOrder, item.getMenuItem(),
                        item.getQuantity(), item.getUnitPrice());
                copy.setNotes(item.getNotes());
                splitOrder.addItem(copy);
            } else if (qtyRemain > 0) {
                // Reduce the original item to only the advancing qty
                item.setQuantity(qtyAdvance);
                // Put the remainder in the split order
                OrderItem copy = new OrderItem(splitOrder, item.getMenuItem(),
                        qtyRemain, item.getUnitPrice());
                copy.setNotes(item.getNotes());
                splitOrder.addItem(copy);
            }
            // qtyRemain == 0 → item fully advances, nothing to split
        }

        // Persist split order (INSERT as PENDING, then set to original status)
        BigDecimal splitSub = splitOrder.getItems().stream()
                .map(OrderItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        splitOrder.setTotalAmount(splitSub.add(splitSub.multiply(VAT_RATE)).setScale(2, RoundingMode.HALF_UP));
        orderDao.save(splitOrder);
        splitOrder.setStatus(originalStatus); // keep PREPARING, not PENDING
        orderDao.save(splitOrder);

        // Recalculate total on the advancing portion
        BigDecimal origSub = order.getItems().stream()
                .map(OrderItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalAmount(origSub.add(origSub.multiply(VAT_RATE)).setScale(2, RoundingMode.HALF_UP));
        orderDao.save(order);

        return updateStatus(orderId, targetStatus);
    }

    public List<Order> findByStatus(OrderStatus status) {
        return orderDao.findByStatus(status);
    }

    public List<Order> findActiveOrders() {
        return orderDao.findActiveOrders();
    }

    public long countByStatus(OrderStatus status) {
        return orderDao.countByStatus(status);
    }

    /**
     * Calculates today's revenue (excluding CANCELLED orders).
     */
    public BigDecimal getTodayRevenue() {
        java.time.Instant startOfDay = java.time.LocalDate.now()
                .atStartOfDay(java.time.ZoneId.systemDefault()).toInstant();
        java.time.Instant now = java.time.Instant.now();
        return orderDao.sumRevenueBetween(startOfDay, now);
    }
}
