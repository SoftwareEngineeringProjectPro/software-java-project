package com.lumiere.restaurant.domain.dao;

import com.lumiere.restaurant.domain.entity.Order;
<<<<<<< HEAD
=======
import com.lumiere.restaurant.domain.entity.QrSession;
>>>>>>> 9804a04 (Feature: Payment panel with German-style partial payments and session-based order scope)
import com.lumiere.restaurant.domain.entity.RestaurantTable;
import com.lumiere.restaurant.domain.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * DAO interface for {@link Order} data access operations.
 *
 * <p>Includes custom query methods for revenue reporting and KDS filtering,
 * in addition to standard CRUD operations.
 */
public interface OrderDao {

    Order save(Order order);

    Optional<Order> findById(UUID id);

    List<Order> findAll();

    List<Order> findByStatus(OrderStatus status);

    List<Order> findByTable(RestaurantTable table);

    List<Order> findActiveOrders();

    List<Order> findByDateRange(Instant from, Instant to);

    void updateStatus(UUID orderId, OrderStatus newStatus);

    BigDecimal sumRevenueBetween(Instant from, Instant to);

    long countByStatus(OrderStatus status);

    void delete(UUID id);
<<<<<<< HEAD
=======

    List<Order> findHistoryBySession(QrSession session);

    /** All orders (any status) belonging to a specific QR session. */
    List<Order> findBySession(QrSession session);
>>>>>>> 9804a04 (Feature: Payment panel with German-style partial payments and session-based order scope)
}
