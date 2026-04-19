package com.lumiere.restaurant.service;

import com.lumiere.restaurant.domain.dao.OrderDao;
import com.lumiere.restaurant.domain.dao.ReviewDao;
import com.lumiere.restaurant.domain.entity.Order;
import com.lumiere.restaurant.domain.entity.Review;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Business service for {@link Review} management.
 *
 * <p>Handles review submission, admin responses, rating statistics, and flagging.
 */
@Service
@Transactional(readOnly = true)
public class ReviewService extends AbstractCrudService<Review> {

    private final ReviewDao reviewDao;
    private final OrderDao orderDao;

    public ReviewService(ReviewDao reviewDao, OrderDao orderDao) {
        this.reviewDao = reviewDao;
        this.orderDao = orderDao;
    }

    @Override
    @Transactional
    public Review save(Review review) {
        return reviewDao.save(review);
    }

    @Override
    public Optional<Review> findById(UUID id) {
        return reviewDao.findById(id);
    }

    @Override
    public List<Review> findAll() {
        return reviewDao.findAll();
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        reviewDao.delete(id);
    }

    /**
     * Submits a new customer review for an order.
     *
     * @param orderId    the UUID of the order being reviewed
     * @param rating     star rating 1–5
     * @param tags       comma-separated tag string
     * @param reviewText optional free text
     * @return the saved review
     */
    @Transactional
    public Review submitReview(UUID orderId, Integer rating, String tags, String reviewText) {
        Order order = orderDao.findById(orderId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Order not found: " + orderId));

        Review review = new Review(order, order.getTable(), rating, reviewText);
        review.setTags(tags);
        return reviewDao.save(review);
    }

    /**
     * Saves an admin response to an existing review.
     */
    @Transactional
    public Review respondToReview(UUID reviewId, String response) {
        Review review = findByIdOrThrow(reviewId);
        review.setAdminResponse(response);
        return reviewDao.save(review);
    }

    /**
     * Toggles the flagged state of a review (flag/unflag).
     */
    @Transactional
    public Review toggleFlag(UUID reviewId) {
        Review review = findByIdOrThrow(reviewId);
        review.setFlagged(!review.isFlagged());
        return reviewDao.save(review);
    }

    public Double getAverageRating() {
        return reviewDao.findAverageRating();
    }

    public long countUnanswered() {
        return reviewDao.countUnanswered();
    }

    public List<Review> findFlagged() {
        return reviewDao.findFlagged();
    }
}
