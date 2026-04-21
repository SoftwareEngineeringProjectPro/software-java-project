package com.lumiere.restaurant.domain.enums;

/**
 * Lifecycle states for a restaurant table.
 *
 * <pre>
 * EMPTY → OCCUPIED → PREPARING → READY → PAYMENT → EMPTY
 *                  ↘ CANCELLED (order cancelled)
 * </pre>
 */
public enum TableStatus {

    EMPTY("Empty", "bg-green-100 text-green-800"),
    OCCUPIED("Occupied", "bg-blue-100 text-blue-800"),
    PREPARING("Preparing", "bg-yellow-100 text-yellow-800"),
    READY("Ready to Serve", "bg-purple-100 text-purple-800"),
    PAYMENT("Awaiting Payment", "bg-orange-100 text-orange-800");

    private final String displayName;
    private final String badgeCss;

    TableStatus(String displayName, String badgeCss) {
        this.displayName = displayName;
        this.badgeCss = badgeCss;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeCss() {
        return badgeCss;
    }
}
