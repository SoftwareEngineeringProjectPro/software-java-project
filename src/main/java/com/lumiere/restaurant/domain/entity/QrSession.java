package com.lumiere.restaurant.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Represents an active customer session at a table, initiated via QR scan.
 *
 * <p>The {@code sessionToken} is a URL-safe random UUID embedded in the QR code.
 * When a customer scans the QR, the token is validated and a session is started.
 * No login is required — the token IS the authentication for customers.
 */
@Entity
@Table(name = "qr_sessions")
@Getter
@Setter
@NoArgsConstructor
public class QrSession extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "table_id", nullable = false)
    private RestaurantTable table;

    @Column(name = "session_token", nullable = false, unique = true, length = 255)
    private String sessionToken;

    @Column(name = "customer_name", length = 100)
    private String customerName;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "expires_at")
    private Instant expiresAt;

    public QrSession(RestaurantTable table, String sessionToken, Instant expiresAt) {
        this.table = table;
        this.sessionToken = sessionToken;
        this.expiresAt = expiresAt;
        this.active = true;
    }

    /**
     * Returns true if this session is still valid (active and not expired).
     */
    public boolean isValid() {
        return active && (expiresAt == null || Instant.now().isBefore(expiresAt));
    }
}
