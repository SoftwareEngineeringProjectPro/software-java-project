package com.lumiere.restaurant.controller.admin;

import com.lumiere.restaurant.domain.enums.OrderStatus;
import com.lumiere.restaurant.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

/**
 * Admin order management — view, filter and update order statuses.
 */
@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public String orders(@RequestParam(required = false) String status, Model model) {
        var orders = (status != null && !status.isBlank())
                ? orderService.findByStatus(OrderStatus.valueOf(status))
                : orderService.findAll();

        model.addAttribute("orders", orders);
        model.addAttribute("statusFilter", status);
        model.addAttribute("pendingCount", orderService.countByStatus(OrderStatus.PENDING));
        model.addAttribute("preparingCount", orderService.countByStatus(OrderStatus.PREPARING));
        model.addAttribute("servedCount", orderService.countByStatus(OrderStatus.SERVED));
        model.addAttribute("todayRevenue", orderService.getTodayRevenue());
        model.addAttribute("activePage", "orders");
        return "admin/orders";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable UUID id,
                               @RequestParam String status,
                               RedirectAttributes ra) {
        try {
            orderService.updateStatus(id, OrderStatus.valueOf(status));
            ra.addFlashAttribute("successMsg", "Order status updated to " + status + ".");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin/orders";
    }
}
