package com.lumiere.restaurant.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * DTO representing a customer's shopping cart, stored in the HTTP session.
 *
 * <p>The cart accumulates {@link CartItemDto} entries as the customer browses.
 * When the customer checks out, this DTO is passed to {@link com.lumiere.restaurant.service.OrderService#placeOrder}.
 */
@Getter
@Setter
@NoArgsConstructor
public class CartDto {

    private static final BigDecimal VAT_RATE = new BigDecimal("0.10");

    private List<CartItemDto> items = new ArrayList<>();
    private String sessionToken;
    private BigDecimal discountAmount = BigDecimal.ZERO;

    /**
     * Adds or increments an item in the cart (no extras variant).
     */
    public void addItem(UUID menuItemId, String menuItemName, BigDecimal price, int quantity) {
        addItem(menuItemId, menuItemName, price, quantity, "", BigDecimal.ZERO);
    }

    /**
     * Adds or increments an item in the cart with optional extras.
     * If the same menuItemId already exists, quantity is incremented and extras are updated.
     */
    public void addItem(UUID menuItemId, String menuItemName, BigDecimal price, int quantity,
                        String extrasLabel, BigDecimal extrasSurcharge) {
        String label = extrasLabel != null ? extrasLabel : "";
        BigDecimal surcharge = extrasSurcharge != null ? extrasSurcharge : BigDecimal.ZERO;
        for (CartItemDto existing : items) {
            if (existing.getMenuItemId().equals(menuItemId)) {
                existing.setQuantity(existing.getQuantity() + quantity);
                existing.setExtrasLabel(label);
                existing.setExtrasSurcharge(surcharge);
                return;
            }
        }
        items.add(new CartItemDto(menuItemId, menuItemName, price, quantity, label, surcharge));
    }

    /**
     * Removes an item from the cart by menu item ID.
     */
    public void removeItem(UUID menuItemId) {
        items.removeIf(item -> item.getMenuItemId().equals(menuItemId));
    }

    /**
     * Updates quantity of a cart item. Removes it if quantity <= 0.
     */
    public void updateQuantity(UUID menuItemId, int newQuantity) {
        if (newQuantity <= 0) {
            removeItem(menuItemId);
            return;
        }
        for (CartItemDto item : items) {
            if (item.getMenuItemId().equals(menuItemId)) {
                item.setQuantity(newQuantity);
                return;
            }
        }
    }

    /**
     * Returns the total quantity of items in the cart (sum of all quantities).
     */
    public int getTotalItemCount() {
        return items.stream().mapToInt(CartItemDto::getQuantity).sum();
    }

    /**
     * Calculates subtotal (sum of all item subtotals, before VAT).
     */
    public BigDecimal getSubtotal() {
        return items.stream()
                .map(CartItemDto::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculates VAT amount (10% of subtotal).
     */
    public BigDecimal getVatAmount() {
        return getSubtotal().multiply(VAT_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Returns the grand total (subtotal + VAT - discount).
     */
    public BigDecimal getTotal() {
        BigDecimal discount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        BigDecimal total = getSubtotal().add(getVatAmount()).subtract(discount);
        return total.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Returns true if the cart is empty.
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Converts CartItemDtos to OrderItemDtos for service layer consumption.
     */
    public List<OrderItemDto> getItems() {
        List<OrderItemDto> orderItems = new ArrayList<>();
        for (CartItemDto cartItem : items) {
            orderItems.add(new OrderItemDto(
                    cartItem.getMenuItemId(),
                    cartItem.getQuantity(),
                    null,
                    cartItem.getExtrasLabel(),
                    cartItem.getExtrasSurcharge()));
        }
        return orderItems;
    }

    /**
     * Returns the raw cart items with full display info.
     */
    public List<CartItemDto> getCartItems() {
        return items;
    }

    // -------------------------------------------------------------------------
    // Inner DTO
    // -------------------------------------------------------------------------

    @Getter
    @Setter
    @NoArgsConstructor
    public static class CartItemDto {
        private UUID menuItemId;
        private String menuItemName;
        private BigDecimal price;
        private Integer quantity;
        private String imageUrl;
        private String extrasLabel = "";
        private BigDecimal extrasSurcharge = BigDecimal.ZERO;

        public CartItemDto(UUID menuItemId, String menuItemName, BigDecimal price, int quantity) {
            this.menuItemId = menuItemId;
            this.menuItemName = menuItemName;
            this.price = price;
            this.quantity = quantity;
        }

        public CartItemDto(UUID menuItemId, String menuItemName, BigDecimal price, int quantity,
                           String extrasLabel, BigDecimal extrasSurcharge) {
            this(menuItemId, menuItemName, price, quantity);
            this.extrasLabel = extrasLabel != null ? extrasLabel : "";
            this.extrasSurcharge = extrasSurcharge != null ? extrasSurcharge : BigDecimal.ZERO;
        }

        /** Effective unit price including any extras surcharge. */
        public BigDecimal getEffectivePrice() {
            BigDecimal surcharge = extrasSurcharge != null ? extrasSurcharge : BigDecimal.ZERO;
            return (price != null ? price : BigDecimal.ZERO).add(surcharge);
        }

        public BigDecimal getSubtotal() {
            if (quantity == null) return BigDecimal.ZERO;
            return getEffectivePrice().multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
        }
    }
}
