package com.lumiere.restaurant.domain.dao;

import com.lumiere.restaurant.domain.entity.Category;
import com.lumiere.restaurant.domain.entity.MenuItem;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * DAO interface for {@link MenuItem} data access operations.
 */
public interface MenuItemDao {

    MenuItem save(MenuItem item);

    Optional<MenuItem> findById(UUID id);

    List<MenuItem> findAll();

    List<MenuItem> findAvailable();

    List<MenuItem> findByCategory(Category category);

    List<MenuItem> findAvailableByCategory(Category category);

    List<MenuItem> searchByKeyword(String keyword);

    void delete(UUID id);

    long countAvailable();
}
