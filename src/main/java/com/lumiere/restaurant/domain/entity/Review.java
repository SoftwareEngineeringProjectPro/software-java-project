package com.lumiere.restaurant.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * A customer review submitted after completing an order.
 *
 * <p>Contains a star rating (1–5), optional tags (Taste, Service, Ambiance, Speed),
 * free-text review, and can receive an admin response.
 */
@Entity
@Table(name = "reviews")
@Getter
@Setter
@NoArgsConstructor
public class Review extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id")
    private Order order;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "table_id")
    private RestaurantTable table;

    @Min(1)
    @Max(5)
    @Column(name = "rating")
    private Integer rating;

    /**
     * Selected tags stored as a comma-separated string (e.g., "Taste,Service").
     * Stored as TEXT for compatibility with Supabase TEXT[] or simple string.
     */
    @Column(name = "tags", columnDefinition = "TEXT")
    private String tags;

    @Column(name = "review_text", columnDefinition = "TEXT")
    private String reviewText;

    @Column(name = "admin_response", columnDefinition = "TEXT")
    private String adminResponse;

    @Column(name = "is_flagged", nullable = false)
    private boolean flagged = false;

    public Review(Order order, RestaurantTable table, Integer rating, String reviewText) {
        this.order = order;
        this.table = table;
        this.rating = rating;
        this.reviewText = reviewText;
    }

    /**
     * Returns the tags as a list by splitting the comma-separated string.
     */
    public List<String> getTagList() {
        if (tags == null || tags.isBlank()) return new ArrayList<>();
        List<String> result = new ArrayList<>();
        for (String tag : tags.split(",")) {
            String trimmed = tag.trim();
            if (!trimmed.isEmpty()) result.add(trimmed);
        }
        return result;
    }
}
