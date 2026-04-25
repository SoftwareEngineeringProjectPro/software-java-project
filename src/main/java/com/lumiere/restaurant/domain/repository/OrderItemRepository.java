package com.lumiere.restaurant.domain.repository;

import com.lumiere.restaurant.domain.entity.Order;
import com.lumiere.restaurant.domain.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {

    List<OrderItem> findByOrder(Order order);

    void deleteByOrder(Order order);

    @Modifying
    @Query(value = "UPDATE order_items SET menu_item_id = NULL WHERE menu_item_id = :menuItemId", nativeQuery = true)
    void nullifyMenuItemReferences(@Param("menuItemId") UUID menuItemId);
}
