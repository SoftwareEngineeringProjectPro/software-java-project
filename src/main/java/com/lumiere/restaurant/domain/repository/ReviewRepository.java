package com.lumiere.restaurant.domain.repository;

import com.lumiere.restaurant.domain.entity.Order;
import com.lumiere.restaurant.domain.entity.RestaurantTable;
import com.lumiere.restaurant.domain.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link Review} entities.
 */
@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {

    List<Review> findAllByOrderByCreatedAtDesc();

    List<Review> findByFlaggedTrue();

    @Query("SELECT AVG(r.rating) FROM Review r")
    Double findAverageRating();

    @Query("SELECT COUNT(r) FROM Review r WHERE r.adminResponse IS NULL AND r.flagged = false")
    long countUnanswered();

    List<Review> findByOrder(Order order);

    List<Review> findByTable(RestaurantTable table);
}
