package com.lumiere.restaurant.domain.dao.impl;

import com.lumiere.restaurant.domain.dao.ReviewDao;
import com.lumiere.restaurant.domain.entity.Order;
import com.lumiere.restaurant.domain.entity.RestaurantTable;
import com.lumiere.restaurant.domain.entity.Review;
import com.lumiere.restaurant.domain.repository.ReviewRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * DAO implementation for {@link Review} — delegates to {@link ReviewRepository}.
 */
@Component
public class ReviewDaoImpl implements ReviewDao {

    private final ReviewRepository reviewRepository;

    public ReviewDaoImpl(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Override
    public Review save(Review review) {
        return reviewRepository.save(review);
    }

    @Override
    public Optional<Review> findById(UUID id) {
        return reviewRepository.findById(id);
    }

    @Override
    public List<Review> findAll() {
        return reviewRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    public List<Review> findFlagged() {
        return reviewRepository.findByFlaggedTrue();
    }

    @Override
    public Double findAverageRating() {
        Double avg = reviewRepository.findAverageRating();
        return avg != null ? avg : 0.0;
    }

    @Override
    public long countUnanswered() {
        return reviewRepository.countUnanswered();
    }

    @Override
    public void delete(UUID id) {
        reviewRepository.deleteById(id);
    }

    @Override
    public List<Review> findByOrder(Order order) {
        return reviewRepository.findByOrder(order);
    }

    @Override
    public List<Review> findByTable(RestaurantTable table) {
        return reviewRepository.findByTable(table);
    }
}
