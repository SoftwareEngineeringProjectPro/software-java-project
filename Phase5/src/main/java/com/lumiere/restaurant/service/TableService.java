package com.lumiere.restaurant.service;

import com.lumiere.restaurant.domain.dao.TableDao;
import com.lumiere.restaurant.domain.entity.RestaurantTable;
import com.lumiere.restaurant.domain.enums.TableStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public TableService(TableDao tableDao) {
        this.tableDao = tableDao;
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
    public RestaurantTable createTable(Integer tableNumber, Integer capacity) {
        RestaurantTable table = new RestaurantTable(tableNumber, capacity);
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
     * Updates a table's number and capacity.
     */
    @Transactional
    public RestaurantTable updateTable(UUID tableId, Integer tableNumber, Integer capacity) {
        RestaurantTable table = findByIdOrThrow(tableId);
        table.setTableNumber(tableNumber);
        table.setCapacity(capacity);
        return tableDao.save(table);
    }
}
