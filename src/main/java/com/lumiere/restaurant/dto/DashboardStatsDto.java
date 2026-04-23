package com.lumiere.restaurant.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO carrying aggregated statistics for the Admin Dashboard.
 * Populated by {@link com.lumiere.restaurant.service.DashboardService}.
 */
@Getter
@Setter
@NoArgsConstructor
public class DashboardStatsDto {

    private BigDecimal todayRevenue;
    private Integer activeTables;
    private Integer pendingOrders;
    private Double averageRating;

    /** Day labels for the weekly chart (Mon, Tue, ..., Sun). */
    private List<String> weeklyLabels;

    /** Revenue amounts corresponding to each day in weeklyLabels. */
    private List<BigDecimal> weeklyRevenues;
}
