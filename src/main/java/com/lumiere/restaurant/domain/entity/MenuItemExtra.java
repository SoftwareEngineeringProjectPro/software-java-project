package com.lumiere.restaurant.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(name = "menu_item_extras")
@Getter @Setter @NoArgsConstructor
public class MenuItemExtra extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_item_id", nullable = false)
    private MenuItem menuItem;

    @NotBlank @Size(max = 100)
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 300)
    private String description;

    @NotNull
    @Column(name = "price_surcharge", nullable = false, precision = 10, scale = 2)
    private BigDecimal priceSurcharge;

    public MenuItemExtra(MenuItem menuItem, String name, String description, BigDecimal priceSurcharge) {
        this.menuItem = menuItem;
        this.name = name;
        this.description = description;
        this.priceSurcharge = priceSurcharge;
    }
}
