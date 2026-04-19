package com.lumiere.restaurant.service;

import com.lumiere.restaurant.domain.dao.CategoryDao;
import com.lumiere.restaurant.domain.dao.MenuItemDao;
import com.lumiere.restaurant.domain.entity.Category;
import com.lumiere.restaurant.domain.entity.MenuItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Business service for {@link MenuItem} management.
 *
 * <p>Handles item CRUD, availability toggling, and search.
 * Validates availability before allowing items to be ordered.
 */
@Service
@Transactional(readOnly = true)
public class MenuService extends AbstractCrudService<MenuItem> {

    private final MenuItemDao menuItemDao;
    private final CategoryDao categoryDao;

    public MenuService(MenuItemDao menuItemDao, CategoryDao categoryDao) {
        this.menuItemDao = menuItemDao;
        this.categoryDao = categoryDao;
    }

    @Override
    @Transactional
    public MenuItem save(MenuItem item) {
        return menuItemDao.save(item);
    }

    @Override
    public Optional<MenuItem> findById(UUID id) {
        return menuItemDao.findById(id);
    }

    @Override
    public List<MenuItem> findAll() {
        return menuItemDao.findAll();
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        menuItemDao.delete(id);
    }

    /**
     * Returns all currently available menu items (for customer browsing).
     */
    public List<MenuItem> findAvailable() {
        return menuItemDao.findAvailable();
    }

    /**
     * Returns available items for a specific category (for customer category filter).
     */
    public List<MenuItem> findAvailableByCategory(UUID categoryId) {
        Category category = categoryDao.findById(categoryId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Category not found: " + categoryId));
        return menuItemDao.findAvailableByCategory(category);
    }

    /**
     * Searches available items by name or description keyword.
     */
    public List<MenuItem> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return findAvailable();
        return menuItemDao.searchByKeyword(keyword.trim());
    }

    /**
     * Creates and saves a new menu item.
     */
    @Transactional
    public MenuItem createItem(UUID categoryId, String name, String description,
                               BigDecimal price, String imageUrl,
                               String ingredients, String allergens) {
        Category category = categoryDao.findById(categoryId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Category not found: " + categoryId));
        MenuItem item = new MenuItem(category, name, description, price);
        item.setImageUrl(imageUrl);
        item.setIngredients(ingredients);
        item.setAllergens(allergens);
        return menuItemDao.save(item);
    }

    /**
     * Toggles the availability flag on a menu item.
     * Unavailable items are not shown to customers.
     */
    @Transactional
    public MenuItem toggleAvailability(UUID itemId) {
        MenuItem item = findByIdOrThrow(itemId);
        item.setAvailable(!item.isAvailable());
        return menuItemDao.save(item);
    }

    public List<MenuItem> findByCategory(UUID categoryId) {
        Category category = categoryDao.findById(categoryId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Category not found: " + categoryId));
        return menuItemDao.findByCategory(category);
    }

    public long countAvailable() {
        return menuItemDao.countAvailable();
    }
}
