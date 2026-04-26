package com.lumiere.restaurant.domain.dao;

import com.lumiere.restaurant.domain.entity.Order;
import com.lumiere.restaurant.domain.entity.RestaurantTable;
import com.lumiere.restaurant.domain.entity.Review;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * DAO interface for {@link Review} data access operations.
 */
public interface ReviewDao {

    Review save(Review review);

    Optional<Review> findById(UUID id);

    List<Review> findAll();

    List<Review> findFlagged();

    Double findAverageRating();

    long countUnanswered();

    void delete(UUID id);

    List<Review> findByOrder(Order order);

    List<Review> findByTable(RestaurantTable table);
}
