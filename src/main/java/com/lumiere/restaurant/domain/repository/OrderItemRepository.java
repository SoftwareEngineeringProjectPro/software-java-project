package com.lumiere.restaurant.domain.repository;

import com.lumiere.restaurant.domain.entity.Order;
import com.lumiere.restaurant.domain.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link OrderItem} entities.
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {

    List<OrderItem> findByOrder(Order order);

    void deleteByOrder(Order order);
}
