package com.lumiere.restaurant.domain.dao.impl;

import com.lumiere.restaurant.domain.dao.MenuItemDao;
import com.lumiere.restaurant.domain.entity.Category;
import com.lumiere.restaurant.domain.entity.MenuItem;
import com.lumiere.restaurant.domain.repository.MenuItemRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * DAO implementation for {@link MenuItem} — delegates to {@link MenuItemRepository}.
 */
@Component
public class MenuItemDaoImpl implements MenuItemDao {

    private final MenuItemRepository menuItemRepository;

    public MenuItemDaoImpl(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }

    @Override
    public MenuItem save(MenuItem item) {
        return menuItemRepository.save(item);
    }

    @Override
    public Optional<MenuItem> findById(UUID id) {
        return menuItemRepository.findById(id);
    }

    @Override
    public List<MenuItem> findAll() {
        return menuItemRepository.findAll();
    }

    @Override
    public List<MenuItem> findAvailable() {
        return menuItemRepository.findByAvailableTrue();
    }

    @Override
    public List<MenuItem> findByCategory(Category category) {
        return menuItemRepository.findByCategory(category);
    }

    @Override
    public List<MenuItem> findAvailableByCategory(Category category) {
        return menuItemRepository.findByCategoryAndAvailableTrue(category);
    }

    @Override
    public List<MenuItem> searchByKeyword(String keyword) {
        return menuItemRepository.searchAvailableByKeyword(keyword);
    }

    @Override
    public void delete(UUID id) {
        menuItemRepository.deleteById(id);
    }

    @Override
    public long countAvailable() {
        return menuItemRepository.countByAvailableTrue();
    }
}
