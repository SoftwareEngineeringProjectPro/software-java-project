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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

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

            OrderItem orderItem = new OrderItem(order, menuItem, itemDto.getQuantity(), menuItem.getPrice());
            orderItem.setNotes(itemDto.getNotes());
            order.addItem(orderItem);
            subtotal = subtotal.add(orderItem.getSubtotal());
        }

        // Calculate total with VAT
        BigDecimal vat = subtotal.multiply(VAT_RATE).setScale(2, RoundingMode.HALF_UP);
        order.setTotalAmount(subtotal.add(vat).setScale(2, RoundingMode.HALF_UP));

        Order saved = orderDao.save(order);

        // Update table status to PREPARING (two-step: EMPTY→OCCUPIED→PREPARING)
        if (table.getStatus() == TableStatus.EMPTY) {
            table.setStatus(TableStatus.OCCUPIED);
        }
        if (table.getStatus() == TableStatus.OCCUPIED) {
            table.setStatus(TableStatus.PREPARING);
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

        // When order is READY, update table status to READY
        if (newStatus == OrderStatus.READY) {
            RestaurantTable table = order.getTable();
            if (table != null) {
                table.setStatus(TableStatus.READY);
                tableDao.save(table);
            }
        }

        // When order is SERVED, update table status to PAYMENT
        if (newStatus == OrderStatus.SERVED) {
            RestaurantTable table = order.getTable();
            if (table != null) {
                table.setStatus(TableStatus.PAYMENT);
                tableDao.save(table);
            }
        }

        return orderDao.save(order);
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
