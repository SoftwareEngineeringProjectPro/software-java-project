package com.lumiere.restaurant.domain.entity;

import com.lumiere.restaurant.domain.enums.TableStatus;
import com.lumiere.restaurant.domain.interfaces.StatusManageable;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a physical table in the restaurant.
 *
 * <p>Implements {@link StatusManageable} to enforce valid status transitions.
 * A QR code is generated for each table and embedded in {@code qrCodeUrl}.
 *
 * <p>Status lifecycle:
 * <pre>EMPTY → OCCUPIED → PREPARING → READY → PAYMENT → EMPTY</pre>
 */
@Entity
@Table(name = "restaurant_tables")
@Getter
@Setter
@NoArgsConstructor
public class RestaurantTable extends BaseEntity implements StatusManageable<TableStatus> {

    @NotNull
    @Min(1)
    @Column(name = "table_number", nullable = false, unique = true)
    private Integer tableNumber;

    @Column(name = "name", length = 60)
    private String name;

    @Column(name = "qr_code_url", columnDefinition = "TEXT")
    private String qrCodeUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TableStatus status = TableStatus.EMPTY;

    @Column(name = "capacity")
    private Integer capacity = 4;

    @Column(name = "waiter_called", nullable = false, columnDefinition = "boolean default false")
    private Boolean waiterCalled = false;

    public RestaurantTable(Integer tableNumber, String name, Integer capacity) {
        this.tableNumber = tableNumber;
        this.name = name;
        this.capacity = capacity;
        this.status = TableStatus.EMPTY;
    }

    /** Returns the display name; falls back to "Masa X" if name is not set. */
    public String getDisplayName() {
        return (name != null && !name.isBlank()) ? name : "Masa " + tableNumber;
    }

    /**
     * Returns whether this table can transition to the given {@code target} status.
     * Transition rules:
     * <ul>
     *   <li>EMPTY      → OCCUPIED</li>
     *   <li>OCCUPIED   → PREPARING, PAYMENT, EMPTY</li>
     *   <li>PREPARING  → READY</li>
     *   <li>READY      → PAYMENT, OCCUPIED</li>
     *   <li>PAYMENT    → EMPTY</li>
     * </ul>
     */
    @Override
    public boolean canTransitionTo(TableStatus target) {
        return switch (this.status) {
            case EMPTY     -> target == TableStatus.OCCUPIED;
            case OCCUPIED  -> target == TableStatus.PREPARING || target == TableStatus.PAYMENT || target == TableStatus.EMPTY;
            case PREPARING -> target == TableStatus.READY;
            case READY     -> target == TableStatus.PAYMENT || target == TableStatus.OCCUPIED;
            case PAYMENT   -> target == TableStatus.EMPTY;
        };
    }
}
