package com.lumiere.restaurant.domain.interfaces;

/**
 * Marks an entity that has a lifecycle status with valid transition rules.
 *
 * <p>Implemented by {@code Order} and {@code RestaurantTable}.
 * Enforces the open/closed principle: status transition logic lives in the enum,
 * the interface provides a contract for all status-aware entities.
 *
 * @param <S> the enum type representing possible statuses
 */
public interface StatusManageable<S extends Enum<S>> {

    /**
     * Returns the current status of this entity.
     */
    S getStatus();

    /**
     * Sets the status of this entity (used internally by services).
     */
    void setStatus(S status);

    /**
     * Returns whether this entity can transition to the given target status.
     *
     * @param target the desired new status
     * @return true if the transition is permitted
     */
    boolean canTransitionTo(S target);
}
