package com.lumiere.restaurant.service;

import com.lumiere.restaurant.domain.dao.OrderDao;
import com.lumiere.restaurant.domain.dao.ReviewDao;
import com.lumiere.restaurant.domain.dao.TableDao;
import com.lumiere.restaurant.domain.enums.OrderStatus;
import com.lumiere.restaurant.domain.enums.TableStatus;
import com.lumiere.restaurant.dto.DashboardStatsDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Service that aggregates statistics for the Admin Dashboard.
 *
 * <p>Collects real-time metrics: daily revenue, active tables, pending orders,
 * average rating, and weekly revenue chart data.
 */
@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final OrderDao orderDao;
    private final TableDao tableDao;
    private final ReviewDao reviewDao;

    public DashboardService(OrderDao orderDao, TableDao tableDao, ReviewDao reviewDao) {
        this.orderDao = orderDao;
        this.tableDao = tableDao;
        this.reviewDao = reviewDao;
    }

    /**
     * Builds the complete dashboard statistics DTO.
     *
     * @return populated {@link DashboardStatsDto}
     */
    public DashboardStatsDto getDashboardStats() {
        DashboardStatsDto stats = new DashboardStatsDto();

        // Today's revenue
        Instant startOfDay = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant now = Instant.now();
        BigDecimal todayRevenue = orderDao.sumRevenueBetween(startOfDay, now);
        stats.setTodayRevenue(todayRevenue != null ? todayRevenue : BigDecimal.ZERO);

        // Active tables (OCCUPIED, PREPARING, READY)
        long activeTables = tableDao.countByStatus(TableStatus.OCCUPIED)
                + tableDao.countByStatus(TableStatus.PREPARING)
                + tableDao.countByStatus(TableStatus.READY);
        stats.setActiveTables((int) activeTables);

        // Pending orders
        long pendingOrders = orderDao.countByStatus(OrderStatus.PENDING)
                + orderDao.countByStatus(OrderStatus.PREPARING);
        stats.setPendingOrders((int) pendingOrders);

        // Average rating
        Double avgRating = reviewDao.findAverageRating();
        stats.setAverageRating(avgRating != null ? avgRating : 0.0);

        // Weekly revenue (last 7 days)
        List<String> labels = new ArrayList<>();
        List<BigDecimal> revenues = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            Instant dayStart = day.atStartOfDay(ZoneId.systemDefault()).toInstant();
            Instant dayEnd = day.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
            BigDecimal dayRevenue = orderDao.sumRevenueBetween(dayStart, dayEnd);
            labels.add(day.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.ENGLISH));
            revenues.add(dayRevenue != null ? dayRevenue : BigDecimal.ZERO);
        }
        stats.setWeeklyLabels(labels);
        stats.setWeeklyRevenues(revenues);

        return stats;
    }
}
