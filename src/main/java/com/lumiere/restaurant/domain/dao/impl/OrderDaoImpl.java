package com.lumiere.restaurant.domain.dao.impl;

import com.lumiere.restaurant.domain.dao.OrderDao;
import com.lumiere.restaurant.domain.entity.Order;
<<<<<<< HEAD
=======
import com.lumiere.restaurant.domain.entity.QrSession;
>>>>>>> 9804a04 (Feature: Payment panel with German-style partial payments and session-based order scope)
import com.lumiere.restaurant.domain.entity.RestaurantTable;
import com.lumiere.restaurant.domain.enums.OrderStatus;
import com.lumiere.restaurant.domain.repository.OrderRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * DAO implementation for {@link Order} — delegates to {@link OrderRepository}.
 *
 * <p>The {@code updateStatus} method loads the entity and updates it inline,
 * demonstrating domain-driven update patterns without exposing the repository.
 */
@Component
public class OrderDaoImpl implements OrderDao {

    private final OrderRepository orderRepository;

    public OrderDaoImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public Order save(Order order) {
        return orderRepository.save(order);
    }

    @Override
    public Optional<Order> findById(UUID id) {
        return orderRepository.findById(id);
    }

    @Override
    public List<Order> findAll() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    public List<Order> findByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    @Override
    public List<Order> findByTable(RestaurantTable table) {
        return orderRepository.findByTable(table);
    }

    @Override
    public List<Order> findActiveOrders() {
        return orderRepository.findActiveOrders();
    }

    @Override
    public List<Order> findByDateRange(Instant from, Instant to) {
        return orderRepository.findByDateRange(from, to);
    }

    @Override
    @Transactional
    public void updateStatus(UUID orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + orderId));
        order.setStatus(newStatus);
        orderRepository.save(order);
    }

    @Override
    public BigDecimal sumRevenueBetween(Instant from, Instant to) {
        BigDecimal result = orderRepository.sumRevenueBetween(from, to);
        return result != null ? result : BigDecimal.ZERO;
    }

    @Override
    public long countByStatus(OrderStatus status) {
        return orderRepository.countByStatus(status);
    }

    @Override
    public void delete(UUID id) {
        orderRepository.deleteById(id);
    }
<<<<<<< HEAD
=======

    @Override
    public List<Order> findHistoryBySession(QrSession session) {
        return orderRepository.findHistoryBySession(session);
    }

    @Override
    public List<Order> findBySession(QrSession session) {
        return orderRepository.findBySession(session);
    }
>>>>>>> 9804a04 (Feature: Payment panel with German-style partial payments and session-based order scope)
}
