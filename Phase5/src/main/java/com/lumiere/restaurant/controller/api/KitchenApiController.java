package com.lumiere.restaurant.controller.api;

import com.lumiere.restaurant.domain.enums.OrderStatus;
import com.lumiere.restaurant.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

/**
 * Form-based controller for Kitchen Display System and Waiter Panel status updates.
 *
 * <p>Accepts form POST from Thymeleaf templates (KDS kanban buttons and waiter panel)
 * and redirects back to the referring page with a flash message.
 */
@Controller
@RequestMapping("/api/kitchen")
public class KitchenApiController {

    private final OrderService orderService;

    public KitchenApiController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Updates order status — called from KDS and Waiter Panel form buttons.
     * Redirects back to the referer (kitchen or waiter page).
     */
    @PostMapping("/orders/{id}/status")
    public String updateStatus(@PathVariable UUID id,
                               @RequestParam String status,
                               HttpServletRequest request,
                               RedirectAttributes ra,
                               Authentication auth) {
        try {
            orderService.updateStatus(id, OrderStatus.valueOf(status));
            ra.addFlashAttribute("successMsg", "Order status updated to " + status + ".");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }

        // Redirect back to referer (KDS or waiter panel)
        String referer = request.getHeader("Referer");
        if (referer != null && (referer.contains("/staff/kitchen") || referer.contains("/staff/waiter"))) {
            return "redirect:" + referer;
        }

        // Default redirect based on role
        if (auth != null && auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_KITCHEN"))) {
            return "redirect:/staff/kitchen";
        }
        return "redirect:/staff/waiter";
    }
}
