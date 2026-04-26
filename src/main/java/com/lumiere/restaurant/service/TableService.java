package com.lumiere.restaurant.service;

import com.lumiere.restaurant.domain.dao.OrderDao;
import com.lumiere.restaurant.domain.dao.QrSessionDao;
import com.lumiere.restaurant.domain.dao.ReviewDao;
import com.lumiere.restaurant.domain.dao.TableDao;
import com.lumiere.restaurant.domain.entity.Order;
import com.lumiere.restaurant.domain.entity.OrderItem;
import com.lumiere.restaurant.domain.entity.QrSession;
import com.lumiere.restaurant.domain.entity.RestaurantTable;
import com.lumiere.restaurant.domain.entity.Review;
import com.lumiere.restaurant.domain.enums.OrderStatus;
import com.lumiere.restaurant.domain.enums.TableStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Business service for {@link RestaurantTable} management.
 *
 * <p>Handles table CRUD, status transitions (validated via {@code canTransitionTo}),
 * and QR code URL updates.
 */
@Service
@Transactional(readOnly = true)
public class TableService extends AbstractCrudService<RestaurantTable> {

    private static final BigDecimal VAT_RATE = new BigDecimal("0.10");

    private final TableDao tableDao;
    private final OrderDao orderDao;
    private final QrSessionDao qrSessionDao;
    private final CustomerAccountService customerAccountService;
    private final ReviewDao reviewDao;

    public TableService(TableDao tableDao, OrderDao orderDao, QrSessionDao qrSessionDao,
                        CustomerAccountService customerAccountService,
                        ReviewDao reviewDao) {
        this.tableDao = tableDao;
        this.orderDao = orderDao;
        this.qrSessionDao = qrSessionDao;
        this.customerAccountService = customerAccountService;
        this.reviewDao = reviewDao;
    }

    @Override
    @Transactional
    public RestaurantTable save(RestaurantTable table) {
        return tableDao.save(table);
    }

    @Override
    public Optional<RestaurantTable> findById(UUID id) {
        return tableDao.findById(id);
    }

    @Override
    public List<RestaurantTable> findAll() {
        return tableDao.findAll();
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        RestaurantTable table = findByIdOrThrow(id);

        // Detach any reviews that reference this table directly
        for (Review r : reviewDao.findByTable(table)) {
            r.setTable(null);
            reviewDao.save(r);
        }

        // Before deleting each order, detach reviews that reference it (FK safety)
        List<Order> orders = orderDao.findByTable(table);
        for (Order o : orders) {
            for (Review r : reviewDao.findByOrder(o)) {
                r.setOrder(null);
                reviewDao.save(r);
            }
            orderDao.delete(o.getId());
        }

        // Delete QR sessions
        List<QrSession> sessions = qrSessionDao.findByTable(table);
        for (QrSession s : sessions) {
            qrSessionDao.delete(s.getId());
        }

        tableDao.delete(id);
    }

    /**
     * Creates a new restaurant table with the given number and capacity.
     *
     * @param tableNumber human-readable number (e.g., 1–20)
     * @param capacity    seating capacity
     * @return the saved table
     */
    @Transactional
    public RestaurantTable createTable(Integer tableNumber, String name, Integer capacity) {
        RestaurantTable table = new RestaurantTable(tableNumber, name, capacity);
        return tableDao.save(table);
    }

    /**
     * Transitions a table to a new status, validating the transition first.
     *
     * @param tableId   the table UUID
     * @param newStatus the desired new status
     * @throws IllegalStateException if the transition is not permitted
     */
    @Transactional
    public RestaurantTable updateStatus(UUID tableId, TableStatus newStatus) {
        RestaurantTable table = findByIdOrThrow(tableId);
        if (!table.canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                    "Cannot transition table from " + table.getStatus() + " to " + newStatus);
        }
        table.setStatus(newStatus);
        return tableDao.save(table);
    }

    /**
     * Deactivates all active QR sessions for a table so that subsequent visits
     * to the table-detail page start with a clean slate.
     */
    private void closeActiveSessions(RestaurantTable table) {
        for (QrSession session : qrSessionDao.findActiveByTable(table)) {
            session.setActive(false);
            qrSessionDao.save(session);
        }
    }

    /**
     * Clears in-flight kitchen/waiter pipeline orders for this table (admin override).
     * {@link OrderStatus#canTransitionTo} does not allow READY → CANCELLED; this matches
     * the force-reset semantics of {@link #resetTable(UUID)}.
     */
    private void cancelInFlightOrdersForTable(RestaurantTable table) {
        for (Order o : orderDao.findByTable(table)) {
            OrderStatus s = o.getStatus();
            if (s == OrderStatus.PENDING || s == OrderStatus.PREPARING || s == OrderStatus.READY) {
                o.setStatus(OrderStatus.CANCELLED);
                orderDao.save(o);
            }
        }
    }

    /**
     * Forcefully resets a table to EMPTY (admin override — bypasses transition rules).
     * Also deactivates any open QR sessions so the detail page shows no stale orders.
     */
    @Transactional
    public RestaurantTable resetTable(UUID tableId) {
        RestaurantTable table = findByIdOrThrow(tableId);
        table.setStatus(TableStatus.EMPTY);
        table.setWaiterCalled(false);
        cancelInFlightOrdersForTable(table);
        closeActiveSessions(table);
        return tableDao.save(table);
    }

    /**
     * Stores the generated QR code URL (data URI or file path) on the table.
     */
    @Transactional
    public void setQrCodeUrl(UUID tableId, String qrUrl) {
        RestaurantTable table = findByIdOrThrow(tableId);
        table.setQrCodeUrl(qrUrl);
        tableDao.save(table);
    }

    public List<RestaurantTable> findByStatus(TableStatus status) {
        return tableDao.findByStatus(status);
    }

    public long countByStatus(TableStatus status) {
        return tableDao.countByStatus(status);
    }

    public Optional<RestaurantTable> findByTableNumber(Integer number) {
        return tableDao.findByTableNumber(number);
    }

    /**
     * Marks all SERVED orders for a table as PAID (with optional discount),
     * then resets the table to EMPTY.
     *
     * @param tableId        the table UUID
     * @param discountAmount discount to subtract from the gross total (may be zero)
     * @return the net amount charged (gross − discount, minimum 0)
     */
    @Transactional
    public BigDecimal checkout(UUID tableId, BigDecimal discountAmount, UUID customerId) {
        RestaurantTable table = findByIdOrThrow(tableId);

        List<Order> orders = orderDao.findByTable(table);
        BigDecimal gross = BigDecimal.ZERO;
        for (Order o : orders) {
            if (o.getStatus() == OrderStatus.CANCELLED || o.getStatus() == OrderStatus.PAID) continue;
            // Mark every non-cancelled, non-paid order as PAID
            o.setStatus(OrderStatus.PAID);
            orderDao.save(o);
            if (o.getTotalAmount() != null) gross = gross.add(o.getTotalAmount());
        }

        BigDecimal discount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        BigDecimal net = gross.subtract(discount).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        if (customerId != null && discount.compareTo(BigDecimal.ZERO) > 0) {
            customerAccountService.redeemPoints(customerId, discount);
        }

        table.setStatus(TableStatus.EMPTY);
        table.setWaiterCalled(false);
        closeActiveSessions(table);
        tableDao.save(table);

        return net;
    }

    /**
     * Marks a single SERVED order as PAID (split-bill / per-person payment).
     * If no more SERVED orders remain for the table, resets the table to EMPTY.
     *
     * @param orderId the order UUID to mark as PAID
     * @return the order's total amount
     */
    @Transactional
    public BigDecimal payOrder(UUID orderId) {
        Order order = orderDao.findById(orderId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Order not found: " + orderId));

        if (order.getStatus() != OrderStatus.SERVED) {
            throw new IllegalStateException("Only served orders can be paid.");
        }

        order.setStatus(OrderStatus.PAID);
        orderDao.save(order);

        BigDecimal total = order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO;

        // Reset table only when no active orders remain (PENDING/PREPARING/READY/SERVED)
        RestaurantTable table = order.getTable();
        boolean anyActiveRemaining = orderDao.findByTable(table).stream()
                .anyMatch(o -> o.getStatus() != OrderStatus.CANCELLED
                             && o.getStatus() != OrderStatus.PAID);
        if (!anyActiveRemaining) {
            table.setStatus(TableStatus.EMPTY);
            table.setWaiterCalled(false);
            closeActiveSessions(table);
            tableDao.save(table);
        }

        return total;
    }

    /**
     * German-style partial payment: pays for specific quantities of specific order items.
     *
     * <p>For each (orderItemId, qtyToPay) entry:
     * <ul>
     *   <li>Paid quantities are moved into a new PAID order.</li>
     *   <li>Remaining quantities stay on the original SERVED order.</li>
     *   <li>Original orders with no items left are marked PAID.</li>
     *   <li>Table resets to EMPTY when no SERVED orders remain.</li>
     * </ul>
     *
     * @param tableId        the table UUID
     * @param itemPayQtys    map of OrderItem UUID → quantity to pay now
     * @param discountAmount discount to subtract from the gross paid amount (may be zero)
     * @return net amount charged for this split payment
     */
    @Transactional
    public BigDecimal splitPay(UUID tableId, Map<UUID, Integer> itemPayQtys, BigDecimal discountAmount, UUID customerId) {
        RestaurantTable table = findByIdOrThrow(tableId);

        // Load all SERVED orders for this table (LEFT JOIN FETCH o.items included)
        List<Order> servedOrders = orderDao.findByTable(table).stream()
                .filter(o -> o.getStatus() == OrderStatus.SERVED)
                .collect(Collectors.toList());

        // Build lookup: orderItemId → OrderItem (items already in memory from FETCH JOIN)
        Map<UUID, OrderItem> itemLookup = new HashMap<>();
        for (Order o : servedOrders) {
            for (OrderItem item : o.getItems()) {
                itemLookup.put(item.getId(), item);
            }
        }

        // New order to hold the quantities being paid now
        // NOTE: We keep PENDING on INSERT to satisfy the DB check constraint,
        // then update to PAID after the row exists.
        QrSession session = servedOrders.isEmpty() ? null : servedOrders.get(0).getSession();
        Order paidOrder = new Order(table, session);
        BigDecimal paidSubtotal = BigDecimal.ZERO;
        Set<Order> affectedOrders = new LinkedHashSet<>();

        for (Map.Entry<UUID, Integer> entry : itemPayQtys.entrySet()) {
            int qtyToPay = entry.getValue();
            if (qtyToPay <= 0) continue;

            OrderItem origItem = itemLookup.get(entry.getKey());
            if (origItem == null) continue; // safety: item not in a SERVED order

            qtyToPay = Math.min(qtyToPay, origItem.getQuantity());
            paidSubtotal = paidSubtotal.add(
                    origItem.getUnitPrice().multiply(BigDecimal.valueOf(qtyToPay)));

            // Record paid quantity in the new PAID order
            OrderItem paidItem = new OrderItem(paidOrder, origItem.getMenuItem(),
                    qtyToPay, origItem.getUnitPrice());
            paidOrder.addItem(paidItem);

            // Reduce or remove the original item (orphanRemoval=true handles deletion)
            if (qtyToPay >= origItem.getQuantity()) {
                origItem.getOrder().getItems().remove(origItem);
            } else {
                origItem.setQuantity(origItem.getQuantity() - qtyToPay);
            }
            affectedOrders.add(origItem.getOrder());
        }

        if (paidOrder.getItems().isEmpty()) return BigDecimal.ZERO;

        // Calculate net amount for this payment (subtotal + VAT − discount)
        BigDecimal paidVat = paidSubtotal.multiply(VAT_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal gross = paidSubtotal.add(paidVat);
        BigDecimal discount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        BigDecimal net = gross.subtract(discount).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        paidOrder.setTotalAmount(net);
        orderDao.save(paidOrder);          // INSERT as PENDING — passes DB check constraint
        paidOrder.setStatus(OrderStatus.PAID);
        orderDao.save(paidOrder);          // UPDATE to PAID — passes DB check constraint

        // Update each affected original order's status and recalculated total
        for (Order affectedOrder : affectedOrders) {
            if (affectedOrder.getItems().isEmpty()) {
                affectedOrder.setStatus(OrderStatus.PAID);
                affectedOrder.setTotalAmount(BigDecimal.ZERO);
                orderDao.save(affectedOrder);
            } else {
                BigDecimal remSub = affectedOrder.getItems().stream()
                        .map(OrderItem::getSubtotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal remVat = remSub.multiply(VAT_RATE).setScale(2, RoundingMode.HALF_UP);
                affectedOrder.setTotalAmount(remSub.add(remVat).setScale(2, RoundingMode.HALF_UP));
                orderDao.save(affectedOrder);
            }
        }

        if (customerId != null && discount.compareTo(BigDecimal.ZERO) > 0) {
            customerAccountService.redeemPoints(customerId, discount);
        }

        // Reset table only when no active orders remain (PENDING/PREPARING/READY/SERVED)
        boolean anyActiveLeft = orderDao.findByTable(table).stream()
                .anyMatch(o -> o.getStatus() != OrderStatus.CANCELLED
                            && o.getStatus() != OrderStatus.PAID);
        if (!anyActiveLeft) {
            table.setStatus(TableStatus.EMPTY);
            table.setWaiterCalled(false);
            closeActiveSessions(table);
            tableDao.save(table);
        }

        return net;
    }

    /**
     * Calculates the current gross bill for a table (sum of all non-cancelled order totals).
     */
    public BigDecimal calculateBillTotal(UUID tableId) {
        RestaurantTable table = findByIdOrThrow(tableId);
        return orderDao.findByTable(table).stream()
                .filter(o -> o.getStatus() != OrderStatus.CANCELLED)
                .map(o -> o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Updates a table's number and capacity.
     */
    @Transactional
    public RestaurantTable updateTable(UUID tableId, Integer tableNumber, String name, Integer capacity) {
        RestaurantTable table = findByIdOrThrow(tableId);
        table.setTableNumber(tableNumber);
        table.setName(name);
        table.setCapacity(capacity);
        return tableDao.save(table);
    }
}
