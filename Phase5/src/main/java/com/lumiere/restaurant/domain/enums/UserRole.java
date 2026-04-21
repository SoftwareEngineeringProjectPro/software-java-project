package com.lumiere.restaurant.domain.enums;

/**
 * Defines the roles available in the Lumière system.
 *
 * <ul>
 *   <li>ADMIN   — Full system access</li>
 *   <li>WAITER  — Table status, order serving</li>
 *   <li>KITCHEN — Kitchen Display System (KDS)</li>
 * </ul>
 *
 * Note: CUSTOMER is not a DB role — customers access via QR session token.
 */
public enum UserRole {
    ADMIN,
    WAITER,
    KITCHEN;

    /**
     * Returns the Spring Security role string (e.g., "ROLE_ADMIN").
     */
    public String getAuthority() {
        return "ROLE_" + this.name();
    }
}
