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
    public Category createCategory(String name, String imageUrl, Integer displayOrder) {
        if (categoryDao.existsByName(name)) {
            throw new IllegalArgumentException("Category already exists: " + name);
        }
<<<<<<< HEAD
        return categoryDao.save(new Category(name, imageUrl, displayOrder));
=======
        Category category = new Category(name, imageUrl, displayOrder);
        return categoryDao.save(category);
>>>>>>> 9804a04 (Feature: Payment panel with German-style partial payments and session-based order scope)
    }

    @Transactional
    public void toggleActive(UUID categoryId) {
        Category category = findByIdOrThrow(categoryId);
        category.setActive(!category.isActive());
        categoryDao.save(category);
    }
}
