package com.lumiere.restaurant.domain.repository;

import com.lumiere.restaurant.domain.entity.Order;
<<<<<<< HEAD
=======
import com.lumiere.restaurant.domain.entity.QrSession;
>>>>>>> 9804a04 (Feature: Payment panel with German-style partial payments and session-based order scope)
import com.lumiere.restaurant.domain.entity.RestaurantTable;
import com.lumiere.restaurant.domain.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link Order} entities.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    // Order.table and OrderItem.menuItem are now FetchType.EAGER — no JOIN FETCH needed for them.
    // DISTINCT + LEFT JOIN FETCH o.items is still required (OneToMany items stays LAZY).

    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items WHERE o.status = :status ORDER BY o.createdAt ASC")
    List<Order> findByStatus(@Param("status") OrderStatus status);

    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items WHERE o.table = :table ORDER BY o.createdAt DESC")
    List<Order> findByTable(@Param("table") RestaurantTable table);

    List<Order> findByTableAndStatus(RestaurantTable table, OrderStatus status);

    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items ORDER BY o.createdAt DESC")
    List<Order> findAllByOrderByCreatedAtDesc();

    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items WHERE o.createdAt BETWEEN :from AND :to ORDER BY o.createdAt DESC")
    List<Order> findByDateRange(@Param("from") Instant from, @Param("to") Instant to);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status != 'CANCELLED' AND o.createdAt BETWEEN :from AND :to")
    BigDecimal sumRevenueBetween(@Param("from") Instant from, @Param("to") Instant to);

    long countByStatus(OrderStatus status);

    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items WHERE o.status IN ('PENDING', 'PREPARING') ORDER BY o.createdAt ASC")
    List<Order> findActiveOrders();
<<<<<<< HEAD
=======

    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items " +
           "WHERE o.session = :session " +
           "AND (o.status = com.lumiere.restaurant.domain.enums.OrderStatus.PAID " +
           "OR o.status = com.lumiere.restaurant.domain.enums.OrderStatus.CANCELLED) " +
           "ORDER BY o.createdAt DESC")
    List<Order> findHistoryBySession(@Param("session") QrSession session);

    /** All orders (any status) belonging to a specific QR session. */
    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items " +
           "WHERE o.session = :session ORDER BY o.createdAt DESC")
    List<Order> findBySession(@Param("session") QrSession session);
>>>>>>> 9804a04 (Feature: Payment panel with German-style partial payments and session-based order scope)
}
