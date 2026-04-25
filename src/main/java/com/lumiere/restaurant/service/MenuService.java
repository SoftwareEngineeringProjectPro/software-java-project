package com.lumiere.restaurant.service;

import com.lumiere.restaurant.domain.dao.CategoryDao;
import com.lumiere.restaurant.domain.dao.MenuItemDao;
import com.lumiere.restaurant.domain.dao.MenuItemExtraDao;
import com.lumiere.restaurant.domain.entity.Category;
import com.lumiere.restaurant.domain.entity.MenuItem;
import com.lumiere.restaurant.domain.entity.MenuItemExtra;
import com.lumiere.restaurant.domain.repository.OrderItemRepository;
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
    private final OrderItemRepository orderItemRepository;

    public MenuService(MenuItemDao menuItemDao, CategoryDao categoryDao,
                       MenuItemExtraDao menuItemExtraDao, OrderItemRepository orderItemRepository) {
        this.menuItemDao = menuItemDao;
        this.categoryDao = categoryDao;
        this.menuItemExtraDao = menuItemExtraDao;
        this.orderItemRepository = orderItemRepository;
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
        findByIdOrThrow(id);
        // Directly update DB via native SQL — bypasses JPA NOT NULL check
        orderItemRepository.nullifyMenuItemReferences(id);
        // Delete extras
        MenuItem item = menuItemDao.findById(id).orElseThrow();
        List<MenuItemExtra> extras = menuItemExtraDao.findByMenuItem(item);
        for (MenuItemExtra extra : extras) {
            menuItemExtraDao.delete(extra.getId());
        }
        menuItemDao.delete(id);
    }

    public List<MenuItem> findAvailable() {
        return menuItemDao.findAvailable();
    }

    public List<MenuItem> findAvailableByCategory(UUID categoryId) {
        Category category = categoryDao.findById(categoryId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Category not found: " + categoryId));
        return menuItemDao.findAvailableByCategory(category);
    }

    public List<MenuItem> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return findAvailable();
        return menuItemDao.searchByKeyword(keyword.trim());
    }

    @Transactional
    public MenuItem createItem(UUID categoryId, String name,
                               String description,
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

    @Transactional
    public MenuItem updateItem(UUID itemId, String name,
                               String description,
                               BigDecimal price, String imageUrl,
                               String ingredients, String allergens) {
        MenuItem item = findByIdOrThrow(itemId);
        item.setName(name);
        item.setDescription(description);
        item.setPrice(price);
        item.setImageUrl(imageUrl != null && !imageUrl.isBlank() ? imageUrl.trim() : null);
        item.setIngredients(ingredients != null && !ingredients.isBlank() ? ingredients.trim() : null);
        item.setAllergens(allergens != null && !allergens.isBlank() ? allergens.trim() : null);
        return menuItemDao.save(item);
    }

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
