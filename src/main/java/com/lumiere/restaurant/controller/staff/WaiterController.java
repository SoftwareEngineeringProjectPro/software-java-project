package com.lumiere.restaurant.controller.staff;

import com.lumiere.restaurant.domain.enums.OrderStatus;
import com.lumiere.restaurant.service.OrderService;
import com.lumiere.restaurant.service.TableService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Waiter panel — table overview, ready-to-serve notifications, active orders.
 */
@Controller
@RequestMapping("/staff/waiter")
public class WaiterController {

    private final OrderService orderService;
    private final TableService tableService;

    public WaiterController(OrderService orderService, TableService tableService) {
        this.orderService = orderService;
        this.tableService = tableService;
    }

    @GetMapping
    public String waiter(Model model) {
        model.addAttribute("tables",       tableService.findAll());
        model.addAttribute("readyOrders",  orderService.findByStatus(OrderStatus.READY));
        model.addAttribute("activeOrders", orderService.findActiveOrders());
        return "staff/waiter";
    }

    @PostMapping("/tables/{id}/dismiss-waiter")
    public String dismissWaiter(@org.springframework.web.bind.annotation.PathVariable java.util.UUID id) {
        tableService.findById(id).ifPresent(t -> {
            t.setWaiterCalled(false);
            tableService.save(t);
        });
        return "redirect:/staff/waiter";
    }
}
