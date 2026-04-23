package com.lumiere.restaurant.controller.admin;

import com.lumiere.restaurant.service.ReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

/**
 * Admin review management — view, respond, and flag customer reviews.
 */
@Controller
@RequestMapping("/admin/reviews")
public class AdminReviewController {

    private final ReviewService reviewService;

    public AdminReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public String reviews(Model model) {
        model.addAttribute("reviews", reviewService.findAll());
        model.addAttribute("avgRating", reviewService.getAverageRating());
        model.addAttribute("unanswered", reviewService.countUnanswered());
        model.addAttribute("activePage", "reviews");
        return "admin/reviews";
    }

    @PostMapping("/{id}/respond")
    public String respond(@PathVariable UUID id,
                          @RequestParam String response,
                          RedirectAttributes ra) {
        reviewService.respondToReview(id, response);
        ra.addFlashAttribute("successMsg", "Response saved.");
        return "redirect:/admin/reviews";
    }

    @PostMapping("/{id}/flag")
    public String flag(@PathVariable UUID id, RedirectAttributes ra) {
        reviewService.toggleFlag(id);
        ra.addFlashAttribute("successMsg", "Review flag updated.");
        return "redirect:/admin/reviews";
    }
}
