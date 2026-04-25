package com.lumiere.restaurant.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a registered customer who can earn and redeem loyalty points.
 *
 * <p>Completely separate from the staff {@link User} entity — authentication
 * is HttpSession-based, not Spring Security.
 *
 * <p>Points: 1 point per 1 TL spent. 100 points = 10 TL discount.
 */
@Entity
@Table(name = "customer_accounts")
@Getter
@Setter
@NoArgsConstructor
public class CustomerAccount extends BaseEntity {

    @NotBlank
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Email
    @NotBlank
    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "points", nullable = false)
    private Integer points = 0;

    public CustomerAccount(String name, String email, String passwordHash, String phone) {
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.phone = phone;
        this.points = 0;
    }

    /** Awards points based on order total (1 point per 1 TL, rounded down). */
    public void awardPoints(java.math.BigDecimal totalAmount) {
        if (totalAmount != null) {
            this.points += totalAmount.intValue();
        }
    }

    /** Returns how much TL discount the customer can get (10 points = 1 TL). */
    public java.math.BigDecimal getRedeemableAmount() {
        if (points == null || points <= 0) return java.math.BigDecimal.ZERO;
        return java.math.BigDecimal.valueOf(points)
                .divide(java.math.BigDecimal.valueOf(10), 2, java.math.RoundingMode.HALF_UP);
    }

    /** Deducts points used for a discount. */
    public void redeemPoints(int pointsUsed) {
        this.points = Math.max(0, this.points - pointsUsed);
    }
}
