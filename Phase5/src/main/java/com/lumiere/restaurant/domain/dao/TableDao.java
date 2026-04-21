package com.lumiere.restaurant.domain.dao;

import com.lumiere.restaurant.domain.entity.RestaurantTable;
import com.lumiere.restaurant.domain.enums.TableStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * DAO interface for {@link RestaurantTable} data access operations.
 */
public interface TableDao {

    RestaurantTable save(RestaurantTable table);

    Optional<RestaurantTable> findById(UUID id);

    Optional<RestaurantTable> findByTableNumber(Integer tableNumber);

    List<RestaurantTable> findAll();

    List<RestaurantTable> findByStatus(TableStatus status);

    void delete(UUID id);

    long countByStatus(TableStatus status);
}
