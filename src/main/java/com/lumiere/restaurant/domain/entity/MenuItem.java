package com.lumiere.restaurant.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * A single item on the restaurant menu.
 *
 * <p>Belongs to a {@link Category}. Can be toggled available/unavailable
 * by admin without deleting. Price uses {@link BigDecimal} for precision.
 */
@Entity
@Table(name = "menu_items")
@Getter
@Setter
@NoArgsConstructor
public class MenuItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private Category category;

    @NotBlank(message = "Item name is required")
    @Size(max = 200)
    @Column(name = "name", nullable = false, length = 200)
    private String name;

<<<<<<< HEAD
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

=======
    @Size(max = 200)
    @Column(name = "name_en", length = 200)
    private String nameEn;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "description_en", columnDefinition = "TEXT")
    private String descriptionEn;

>>>>>>> a9fe1d2 (Feature: An Edit function for managing existing products has been added to the admin menu - MenuService.updateItem(): Updates all fields (TR/EN name, description, price, etc.)- AdminMenuController: The POST /admin/menu/items/{id}/update endpoint has been added- admin/menu.html: An Edit button has been added to each product row→ When the modal opens, existing values are automatically populated→ TR and EN names/descriptions can be edited side by side- This allows English equivalents to be entered for existing Turkish products)
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "ingredients", columnDefinition = "TEXT")
    private String ingredients;

    @Column(name = "allergens", columnDefinition = "TEXT")
    private String allergens;

    @Column(name = "is_available", nullable = false)
    private boolean available = true;

    public MenuItem(Category category, String name, String description, BigDecimal price) {
        this.category = category;
        this.name = name;
        this.description = description;
        this.price = price;
    }
}
