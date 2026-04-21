package com.lumiere.restaurant.controller.admin;

import com.lumiere.restaurant.service.DashboardService;
import com.lumiere.restaurant.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Admin dashboard controller — aggregates stats and active orders.
 */
@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final DashboardService dashboardService;
    private final OrderService orderService;

    public AdminDashboardController(DashboardService dashboardService, OrderService orderService) {
        this.dashboardService = dashboardService;
        this.orderService = orderService;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("stats", dashboardService.getDashboardStats());
        model.addAttribute("activeOrders", orderService.findActiveOrders());
        model.addAttribute("activePage", "dashboard");
        return "admin/dashboard";
    }
}
