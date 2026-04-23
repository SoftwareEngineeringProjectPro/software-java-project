package com.lumiere.restaurant.service;

import com.lumiere.restaurant.domain.dao.CategoryDao;
import com.lumiere.restaurant.domain.entity.Category;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Business service for {@link Category} management.
 */
@Service
@Transactional(readOnly = true)
public class CategoryService extends AbstractCrudService<Category> {

    private final CategoryDao categoryDao;

    public CategoryService(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    @Override
    @Transactional
    public Category save(Category category) {
        return categoryDao.save(category);
    }

    @Override
    public Optional<Category> findById(UUID id) {
        return categoryDao.findById(id);
    }

    @Override
    public List<Category> findAll() {
        return categoryDao.findAll();
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        categoryDao.delete(id);
    }

    /**
     * Returns only active categories, ordered by display order.
     * Used by the customer menu to populate the navigation tabs.
     */
    public List<Category> findActiveCategories() {
        return categoryDao.findActiveCategories();
    }

    @Transactional
<<<<<<< HEAD
    public Category createCategory(String name, String imageUrl, Integer displayOrder) {
        if (categoryDao.existsByName(name)) {
            throw new IllegalArgumentException("Category already exists: " + name);
        }
        return categoryDao.save(new Category(name, imageUrl, displayOrder));
=======
    public Category createCategory(String name, String nameEn, String imageUrl, Integer displayOrder) {
        if (categoryDao.existsByName(name)) {
            throw new IllegalArgumentException("Category already exists: " + name);
        }
        Category category = new Category(name, imageUrl, displayOrder);
        category.setNameEn(nameEn != null && !nameEn.isBlank() ? nameEn.trim() : null);
        return categoryDao.save(category);
>>>>>>> a9fe1d2 (Feature: An Edit function for managing existing products has been added to the admin menu - MenuService.updateItem(): Updates all fields (TR/EN name, description, price, etc.)- AdminMenuController: The POST /admin/menu/items/{id}/update endpoint has been added- admin/menu.html: An Edit button has been added to each product row→ When the modal opens, existing values are automatically populated→ TR and EN names/descriptions can be edited side by side- This allows English equivalents to be entered for existing Turkish products)
    }

    @Transactional
    public void toggleActive(UUID categoryId) {
        Category category = findByIdOrThrow(categoryId);
        category.setActive(!category.isActive());
        categoryDao.save(category);
    }
}
