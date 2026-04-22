package com.lumiere.restaurant.domain.repository;

import com.lumiere.restaurant.domain.entity.MenuItem;
import com.lumiere.restaurant.domain.entity.MenuItemExtra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface MenuItemExtraRepository extends JpaRepository<MenuItemExtra, UUID> {
    List<MenuItemExtra> findByMenuItemOrderByName(MenuItem menuItem);
}
