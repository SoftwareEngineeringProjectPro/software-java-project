package com.lumiere.restaurant.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * DTO for submitting a customer review from the review form.
 * Validated by Bean Validation before reaching the service layer.
 */
@Getter
@Setter
@NoArgsConstructor
public class ReviewDto {

    @NotNull
    private UUID orderId;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private Integer rating;

    /** Comma-separated tag string, e.g. "Taste,Service" */
    private String tags;

    private String reviewText;
}
