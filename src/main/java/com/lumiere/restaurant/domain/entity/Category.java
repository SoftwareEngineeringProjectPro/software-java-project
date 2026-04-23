package com.lumiere.restaurant.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * A menu category (e.g., Coffee, Desserts, Ice Cream).
 *
 * <p>Categories group {@link MenuItem}s and appear in the customer menu
 * navigation bar. Display order controls the sort sequence.
 */
@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
public class Category extends BaseEntity {

    @NotBlank(message = "Category name is required")
    @Size(max = 100)
    @Column(name = "name", nullable = false, length = 100)
    private String name;

<<<<<<< HEAD
=======
    @Size(max = 100)
    @Column(name = "name_en", length = 100)
    private String nameEn;

>>>>>>> a9fe1d2 (Feature: An Edit function for managing existing products has been added to the admin menu - MenuService.updateItem(): Updates all fields (TR/EN name, description, price, etc.)- AdminMenuController: The POST /admin/menu/items/{id}/update endpoint has been added- admin/menu.html: An Edit button has been added to each product row→ When the modal opens, existing values are automatically populated→ TR and EN names/descriptions can be edited side by side- This allows English equivalents to be entered for existing Turkish products)
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "display_order")
    private Integer displayOrder = 0;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<MenuItem> menuItems = new ArrayList<>();

    public Category(String name, String imageUrl, Integer displayOrder) {
        this.name = name;
        this.imageUrl = imageUrl;
        this.displayOrder = displayOrder;
    }
}
