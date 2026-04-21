package com.lumiere.restaurant.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

/**
 * Abstract base class for all JPA entities in the Lumière system.
 *
 * <p>Provides common fields via JPA inheritance ({@code @MappedSuperclass}):
 * <ul>
 *   <li>{@code id}        — UUID primary key, auto-generated</li>
 *   <li>{@code createdAt} — automatically set on persist</li>
 *   <li>{@code updatedAt} — automatically updated on merge</li>
 * </ul>
 *
 * <p>All domain entities (User, Order, MenuItem, etc.) extend this class.
 * This applies the <b>Inheritance</b> OOP principle to eliminate boilerplate
 * across the entity layer.
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @CreatedDate
    @Column(name = "created_at", updatable = false, nullable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    /**
     * Converts {@code createdAt} (UTC Instant) to {@link LocalDateTime} in the
     * system default timezone. Use in Thymeleaf with {@code #temporals.format()}.
     */
    public LocalDateTime getCreatedAtLocal() {
        return createdAt != null
                ? createdAt.atZone(ZoneId.systemDefault()).toLocalDateTime()
                : null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BaseEntity other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
