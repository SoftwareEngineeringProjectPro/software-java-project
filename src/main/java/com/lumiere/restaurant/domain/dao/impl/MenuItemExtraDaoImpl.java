package com.lumiere.restaurant.domain.dao.impl;

import com.lumiere.restaurant.domain.dao.MenuItemExtraDao;
import com.lumiere.restaurant.domain.entity.MenuItem;
import com.lumiere.restaurant.domain.entity.MenuItemExtra;
import com.lumiere.restaurant.domain.repository.MenuItemExtraRepository;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class MenuItemExtraDaoImpl implements MenuItemExtraDao {

    private final MenuItemExtraRepository repository;

    public MenuItemExtraDaoImpl(MenuItemExtraRepository repository) {
        this.repository = repository;
    }

    @Override public MenuItemExtra save(MenuItemExtra e) { return repository.save(e); }
    @Override public Optional<MenuItemExtra> findById(UUID id) { return repository.findById(id); }
    @Override public List<MenuItemExtra> findByMenuItem(MenuItem item) { return repository.findByMenuItemOrderByName(item); }
    @Override public void delete(UUID id) { repository.deleteById(id); }
}
