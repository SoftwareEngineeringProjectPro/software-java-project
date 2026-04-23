package com.lumiere.restaurant.domain.dao;

import com.lumiere.restaurant.domain.entity.MenuItem;
import com.lumiere.restaurant.domain.entity.MenuItemExtra;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MenuItemExtraDao {
    MenuItemExtra save(MenuItemExtra extra);
    Optional<MenuItemExtra> findById(UUID id);
    List<MenuItemExtra> findByMenuItem(MenuItem menuItem);
    void delete(UUID id);
}
