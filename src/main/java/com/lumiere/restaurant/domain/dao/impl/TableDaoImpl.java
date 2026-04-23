package com.lumiere.restaurant.domain.dao.impl;

import com.lumiere.restaurant.domain.dao.TableDao;
import com.lumiere.restaurant.domain.entity.RestaurantTable;
import com.lumiere.restaurant.domain.enums.TableStatus;
import com.lumiere.restaurant.domain.repository.TableRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * DAO implementation for {@link RestaurantTable} — delegates to {@link TableRepository}.
 */
@Component
public class TableDaoImpl implements TableDao {

    private final TableRepository tableRepository;

    public TableDaoImpl(TableRepository tableRepository) {
        this.tableRepository = tableRepository;
    }

    @Override
    public RestaurantTable save(RestaurantTable table) {
        return tableRepository.save(table);
    }

    @Override
    public Optional<RestaurantTable> findById(UUID id) {
        return tableRepository.findById(id);
    }

    @Override
    public Optional<RestaurantTable> findByTableNumber(Integer tableNumber) {
        return tableRepository.findByTableNumber(tableNumber);
    }

    @Override
    public List<RestaurantTable> findAll() {
        return tableRepository.findAllByOrderByTableNumberAsc();
    }

    @Override
    public List<RestaurantTable> findByStatus(TableStatus status) {
        return tableRepository.findByStatus(status);
    }

    @Override
    public void delete(UUID id) {
        tableRepository.deleteById(id);
    }

    @Override
    public long countByStatus(TableStatus status) {
        return tableRepository.countByStatus(status);
    }
}
