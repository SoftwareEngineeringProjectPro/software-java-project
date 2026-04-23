package com.lumiere.restaurant.controller.customer;

import com.lumiere.restaurant.domain.dao.QrSessionDao;
import com.lumiere.restaurant.domain.entity.QrSession;
import com.lumiere.restaurant.service.ReviewService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

/**
 * Customer review submission + public review display.
 */
@Controller
@RequestMapping("/customer/review")
public class ReviewController {

    private final ReviewService reviewService;
    private final QrSessionDao qrSessionDao;

    public ReviewController(ReviewService reviewService, QrSessionDao qrSessionDao) {
        this.reviewService = reviewService;
        this.qrSessionDao = qrSessionDao;
    }

    @GetMapping
    public String reviewPage(@RequestParam String token, HttpSession session, Model model) {
        QrSession qrSession = qrSessionDao.findActiveByToken(token)
                .filter(QrSession::isValid).orElse(null);
        if (qrSession == null) return "redirect:/customer/menu?token=" + token;

        UUID lastOrderId = (UUID) session.getAttribute("lastOrderId_" + token);
        model.addAttribute("sessionToken", token);
        model.addAttribute("tableNumber", qrSession.getTable().getTableNumber());
        model.addAttribute("tableName", qrSession.getTable().getDisplayName());
        model.addAttribute("orderId", lastOrderId);
        model.addAttribute("noOrder", lastOrderId == null);
        model.addAttribute("submitted", false);

        // Public reviews — flagged ones are hidden
        var publicReviews = reviewService.findAll().stream()
                .filter(r -> !r.isFlagged() && r.getReviewText() != null && !r.getReviewText().isBlank())
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .limit(20)
                .toList();
        model.addAttribute("publicReviews", publicReviews);
        model.addAttribute("averageRating", reviewService.getAverageRating());

        return "customer/review";
    }

    @PostMapping
    public String submitReview(@RequestParam String token,
                               @RequestParam(required = false) UUID orderId,
                               @RequestParam Integer rating,
                               @RequestParam(required = false) String tags,
                               @RequestParam(required = false) String reviewText,
                               HttpSession session,
                               Model model) {

        QrSession qrSession = qrSessionDao.findActiveByToken(token)
                .filter(QrSession::isValid).orElse(null);
        if (qrSession == null) return "redirect:/customer/menu?token=" + token;

        try {
            reviewService.submitReview(orderId, rating, tags, reviewText);
            session.removeAttribute("lastOrderId_" + token);
            model.addAttribute("sessionToken", token);
            model.addAttribute("tableNumber", qrSession.getTable().getTableNumber());
        model.addAttribute("tableName", qrSession.getTable().getDisplayName());
            model.addAttribute("submitted", true);

            var publicReviews = reviewService.findAll().stream()
                    .filter(r -> !r.isFlagged() && r.getReviewText() != null && !r.getReviewText().isBlank())
                    .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                    .limit(20).toList();
            model.addAttribute("publicReviews", publicReviews);
            model.addAttribute("averageRating", reviewService.getAverageRating());
            return "customer/review";
        } catch (Exception e) {
            model.addAttribute("sessionToken", token);
            model.addAttribute("tableNumber", qrSession.getTable().getTableNumber());
        model.addAttribute("tableName", qrSession.getTable().getDisplayName());
            model.addAttribute("orderId", orderId);
            model.addAttribute("noOrder", false);
            model.addAttribute("submitted", false);
            model.addAttribute("errorMsg", "Failed to submit review: " + e.getMessage());
            return "customer/review";
        }
    }
}
