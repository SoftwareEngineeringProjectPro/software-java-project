package com.lumiere.restaurant.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO representing a single line item to be added to an order.
 * Used when transferring cart item data from controller to service.
 */
@Getter
@Setter
@NoArgsConstructor
public class OrderItemDto {

    @NotNull(message = "Menu item ID is required")
    private UUID menuItemId;

    @NotNull
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    private String notes;
    private String extrasLabel;
    private BigDecimal extrasSurcharge = BigDecimal.ZERO;

    public OrderItemDto(UUID menuItemId, Integer quantity, String notes) {
        this.menuItemId = menuItemId;
        this.quantity = quantity;
        this.notes = notes;
    }

    public OrderItemDto(UUID menuItemId, Integer quantity, String notes,
                        String extrasLabel, BigDecimal extrasSurcharge) {
        this(menuItemId, quantity, notes);
        this.extrasLabel = extrasLabel;
        this.extrasSurcharge = extrasSurcharge != null ? extrasSurcharge : BigDecimal.ZERO;
    }
}
