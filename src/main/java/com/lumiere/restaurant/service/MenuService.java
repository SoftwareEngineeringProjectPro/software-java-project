package com.lumiere.restaurant.service;

import com.lumiere.restaurant.domain.dao.CategoryDao;
import com.lumiere.restaurant.domain.dao.MenuItemDao;
import com.lumiere.restaurant.domain.dao.MenuItemExtraDao;
import com.lumiere.restaurant.domain.entity.Category;
import com.lumiere.restaurant.domain.entity.MenuItem;
import com.lumiere.restaurant.domain.entity.MenuItemExtra;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class MenuService extends AbstractCrudService<MenuItem> {

    private final MenuItemDao menuItemDao;
    private final CategoryDao categoryDao;
    private final MenuItemExtraDao menuItemExtraDao;

    public MenuService(MenuItemDao menuItemDao, CategoryDao categoryDao, MenuItemExtraDao menuItemExtraDao) {
        this.menuItemDao = menuItemDao;
        this.categoryDao = categoryDao;
        this.menuItemExtraDao = menuItemExtraDao;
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

    public List<MenuItem> findAvailable() {
        return menuItemDao.findAvailable();
    }

    public List<MenuItem> findAvailableByCategory(UUID categoryId) {
        Category category = categoryDao.findById(categoryId)
<<<<<<< HEAD
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Category not found: " + categoryId));
=======
                .orElseThrow(
                        () -> new jakarta.persistence.EntityNotFoundException("Category not found: " + categoryId));
>>>>>>> a9fe1d2 (Feature: An Edit function for managing existing products has been added to the admin menu - MenuService.updateItem(): Updates all fields (TR/EN name, description, price, etc.)- AdminMenuController: The POST /admin/menu/items/{id}/update endpoint has been added- admin/menu.html: An Edit button has been added to each product row→ When the modal opens, existing values are automatically populated→ TR and EN names/descriptions can be edited side by side- This allows English equivalents to be entered for existing Turkish products)
        return menuItemDao.findAvailableByCategory(category);
    }

    public List<MenuItem> search(String keyword) {
<<<<<<< HEAD
        if (keyword == null || keyword.isBlank()) return findAvailable();
=======
        if (keyword == null || keyword.isBlank())
            return findAvailable();
>>>>>>> a9fe1d2 (Feature: An Edit function for managing existing products has been added to the admin menu - MenuService.updateItem(): Updates all fields (TR/EN name, description, price, etc.)- AdminMenuController: The POST /admin/menu/items/{id}/update endpoint has been added- admin/menu.html: An Edit button has been added to each product row→ When the modal opens, existing values are automatically populated→ TR and EN names/descriptions can be edited side by side- This allows English equivalents to be entered for existing Turkish products)
        return menuItemDao.searchByKeyword(keyword.trim());
    }

    @Transactional
<<<<<<< HEAD
    public MenuItem createItem(UUID categoryId, String name, String description,
                               BigDecimal price, String imageUrl,
                               String ingredients, String allergens) {
        Category category = categoryDao.findById(categoryId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Category not found: " + categoryId));
        MenuItem item = new MenuItem(category, name, description, price);
=======
    public MenuItem createItem(UUID categoryId, String name, String nameEn,
            String description, String descriptionEn,
            BigDecimal price, String imageUrl,
            String ingredients, String allergens) {
        Category category = categoryDao.findById(categoryId)
                .orElseThrow(
                        () -> new jakarta.persistence.EntityNotFoundException("Category not found: " + categoryId));
        MenuItem item = new MenuItem(category, name, description, price);
        item.setNameEn(nameEn != null && !nameEn.isBlank() ? nameEn.trim() : null);
        item.setDescriptionEn(descriptionEn != null && !descriptionEn.isBlank() ? descriptionEn.trim() : null);
>>>>>>> a9fe1d2 (Feature: An Edit function for managing existing products has been added to the admin menu - MenuService.updateItem(): Updates all fields (TR/EN name, description, price, etc.)- AdminMenuController: The POST /admin/menu/items/{id}/update endpoint has been added- admin/menu.html: An Edit button has been added to each product row→ When the modal opens, existing values are automatically populated→ TR and EN names/descriptions can be edited side by side- This allows English equivalents to be entered for existing Turkish products)
        item.setImageUrl(imageUrl);
        item.setIngredients(ingredients);
        item.setAllergens(allergens);
        return menuItemDao.save(item);
    }

    @Transactional
<<<<<<< HEAD
=======
    public MenuItem updateItem(UUID itemId, String name, String nameEn,
            String description, String descriptionEn,
            BigDecimal price, String imageUrl,
            String ingredients, String allergens) {
        MenuItem item = findByIdOrThrow(itemId);
        item.setName(name);
        item.setNameEn(nameEn != null && !nameEn.isBlank() ? nameEn.trim() : null);
        item.setDescription(description);
        item.setDescriptionEn(descriptionEn != null && !descriptionEn.isBlank() ? descriptionEn.trim() : null);
        item.setPrice(price);
        item.setImageUrl(imageUrl != null && !imageUrl.isBlank() ? imageUrl.trim() : null);
        item.setIngredients(ingredients != null && !ingredients.isBlank() ? ingredients.trim() : null);
        item.setAllergens(allergens != null && !allergens.isBlank() ? allergens.trim() : null);
        return menuItemDao.save(item);
    }

    @Transactional
>>>>>>> a9fe1d2 (Feature: An Edit function for managing existing products has been added to the admin menu - MenuService.updateItem(): Updates all fields (TR/EN name, description, price, etc.)- AdminMenuController: The POST /admin/menu/items/{id}/update endpoint has been added- admin/menu.html: An Edit button has been added to each product row→ When the modal opens, existing values are automatically populated→ TR and EN names/descriptions can be edited side by side- This allows English equivalents to be entered for existing Turkish products)
    public MenuItem toggleAvailability(UUID itemId) {
        MenuItem item = findByIdOrThrow(itemId);
        item.setAvailable(!item.isAvailable());
        return menuItemDao.save(item);
    }

    public List<MenuItem> findByCategory(UUID categoryId) {
        Category category = categoryDao.findById(categoryId)
<<<<<<< HEAD
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Category not found: " + categoryId));
=======
                .orElseThrow(
                        () -> new jakarta.persistence.EntityNotFoundException("Category not found: " + categoryId));
>>>>>>> a9fe1d2 (Feature: An Edit function for managing existing products has been added to the admin menu - MenuService.updateItem(): Updates all fields (TR/EN name, description, price, etc.)- AdminMenuController: The POST /admin/menu/items/{id}/update endpoint has been added- admin/menu.html: An Edit button has been added to each product row→ When the modal opens, existing values are automatically populated→ TR and EN names/descriptions can be edited side by side- This allows English equivalents to be entered for existing Turkish products)
        return menuItemDao.findByCategory(category);
    }

    public long countAvailable() {
        return menuItemDao.countAvailable();
    }

    // ── Extras ────────────────────────────────────────────────────────────────

    public List<MenuItemExtra> getExtrasForItem(UUID itemId) {
        MenuItem item = findByIdOrThrow(itemId);
        return menuItemExtraDao.findByMenuItem(item);
    }

    @Transactional
    public MenuItemExtra addExtra(UUID itemId, String name, String description, BigDecimal priceSurcharge) {
        MenuItem item = findByIdOrThrow(itemId);
        return menuItemExtraDao.save(new MenuItemExtra(item, name, description, priceSurcharge));
    }

    @Transactional
    public void removeExtra(UUID extraId) {
        menuItemExtraDao.delete(extraId);
    }
}
