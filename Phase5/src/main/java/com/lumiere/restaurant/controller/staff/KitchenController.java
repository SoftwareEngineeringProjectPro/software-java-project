package com.lumiere.restaurant.controller.staff;

import com.lumiere.restaurant.domain.enums.OrderStatus;
import com.lumiere.restaurant.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Kitchen Display System (KDS) — shows orders in kanban columns.
 */
@Controller
@RequestMapping("/staff/kitchen")
public class KitchenController {

    private final OrderService orderService;

    public KitchenController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public String kitchen(Model model) {
        model.addAttribute("pendingOrders",   orderService.findByStatus(OrderStatus.PENDING));
        model.addAttribute("preparingOrders", orderService.findByStatus(OrderStatus.PREPARING));
        model.addAttribute("readyOrders",     orderService.findByStatus(OrderStatus.READY));
        return "staff/kitchen";
    }
}
