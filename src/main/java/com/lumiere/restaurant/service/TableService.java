package com.lumiere.restaurant.service;

import com.lumiere.restaurant.domain.dao.OrderDao;
import com.lumiere.restaurant.domain.dao.TableDao;
import com.lumiere.restaurant.domain.entity.Order;
import com.lumiere.restaurant.domain.entity.RestaurantTable;
import com.lumiere.restaurant.domain.enums.OrderStatus;
import com.lumiere.restaurant.domain.enums.TableStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Business service for {@link RestaurantTable} management.
 *
 * <p>Handles table CRUD, status transitions (validated via {@code canTransitionTo}),
 * and QR code URL updates.
 */
@Service
@Transactional(readOnly = true)
public class TableService extends AbstractCrudService<RestaurantTable> {

    private final TableDao tableDao;
    private final OrderDao orderDao;

    public TableService(TableDao tableDao, OrderDao orderDao) {
        this.tableDao = tableDao;
        this.orderDao = orderDao;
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
     * Forcefully resets a table to EMPTY (admin override — bypasses transition rules).
     */
    @Transactional
    public RestaurantTable resetTable(UUID tableId) {
        RestaurantTable table = findByIdOrThrow(tableId);
        table.setStatus(TableStatus.EMPTY);
        table.setWaiterCalled(false);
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
    public BigDecimal checkout(UUID tableId, BigDecimal discountAmount) {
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

        table.setStatus(TableStatus.EMPTY);
        table.setWaiterCalled(false);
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
            throw new IllegalStateException("Sadece servis edilmiş siparişler ödenebilir.");
        }

        order.setStatus(OrderStatus.PAID);
        orderDao.save(order);

        BigDecimal total = order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO;

        // If no SERVED orders remain for this table → reset table to EMPTY
        RestaurantTable table = order.getTable();
        boolean anyServedRemaining = orderDao.findByTable(table).stream()
                .anyMatch(o -> o.getStatus() == OrderStatus.SERVED);
        if (!anyServedRemaining) {
            table.setStatus(TableStatus.EMPTY);
            table.setWaiterCalled(false);
            tableDao.save(table);
        }

        return total;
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
