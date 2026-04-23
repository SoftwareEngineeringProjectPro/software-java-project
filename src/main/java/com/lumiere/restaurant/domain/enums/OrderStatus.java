package com.lumiere.restaurant.domain.enums;

/**
 * Lifecycle states for a customer order.
 *
 * <pre>
 * PENDING → PREPARING → READY → SERVED
 *         ↘ CANCELLED
 * </pre>
 */
public enum OrderStatus {

    PENDING("Pending", "bg-yellow-100 text-yellow-800"),
    PREPARING("Preparing", "bg-blue-100 text-blue-800"),
    READY("Ready", "bg-green-100 text-green-800"),
    SERVED("Served", "bg-gray-100 text-gray-700"),
    PAID("Ödendi", "bg-emerald-100 text-emerald-800"),
    CANCELLED("Cancelled", "bg-red-100 text-red-800");

    private final String displayName;
    private final String badgeCss;

    OrderStatus(String displayName, String badgeCss) {
        this.displayName = displayName;
        this.badgeCss = badgeCss;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeCss() {
        return badgeCss;
    }

    /**
     * Validates if a transition from this status to {@code target} is allowed.
     *
     * @param target the target status to transition into
     * @return true if the transition is valid
     */
    public boolean canTransitionTo(OrderStatus target) {
        return switch (this) {
            case PENDING   -> target == PREPARING || target == CANCELLED;
            case PREPARING -> target == READY     || target == CANCELLED;
            case READY     -> target == SERVED;
            case SERVED    -> target == PAID;
            case PAID, CANCELLED -> false;
        };
    }
}
