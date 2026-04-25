package com.lumiere.restaurant.controller.customer;

import com.lumiere.restaurant.domain.dao.OrderDao;
import com.lumiere.restaurant.domain.dao.QrSessionDao;
import com.lumiere.restaurant.domain.entity.CustomerAccount;
import com.lumiere.restaurant.domain.entity.QrSession;
import com.lumiere.restaurant.domain.enums.OrderStatus;
import com.lumiere.restaurant.dto.CartDto;
import com.lumiere.restaurant.service.CustomerAccountService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

/**
 * Customer account/session info page.
 * Shows table info, active orders, and customer profile/points if logged in.
 */
@Controller
@RequestMapping("/customer")
public class CustomerAccountController {

    private final QrSessionDao qrSessionDao;
    private final OrderDao orderDao;
    private final CustomerAccountService customerAccountService;

    public CustomerAccountController(QrSessionDao qrSessionDao, OrderDao orderDao,
                                     CustomerAccountService customerAccountService) {
        this.qrSessionDao = qrSessionDao;
        this.orderDao = orderDao;
        this.customerAccountService = customerAccountService;
    }

    @GetMapping("/account")
    public String account(@RequestParam(required = false) String token,
                          HttpSession session,
                          Model model) {

        if (token == null || token.isBlank()) {
            return "customer/invalid-session";
        }

        QrSession qrSession = qrSessionDao.findActiveByToken(token)
                .filter(QrSession::isValid)
                .orElse(null);

        if (qrSession == null) return "customer/invalid-session";

        CartDto cart = (CartDto) session.getAttribute("cart_" + token);
        int cartCount = cart != null ? cart.getTotalItemCount() : 0;

        // Show only orders from the current QR session (not from past sittings at this table).
        // SERVED and PAID orders are excluded — those are already settled; CANCELLED are excluded too.
        var activeOrders = orderDao.findBySession(qrSession)
                .stream()
                .filter(o -> o.getStatus() != OrderStatus.SERVED
                          && o.getStatus() != OrderStatus.PAID
                          && o.getStatus() != OrderStatus.CANCELLED)
                .toList();

        model.addAttribute("sessionToken", token);
        model.addAttribute("tableNumber", qrSession.getTable().getTableNumber());
        model.addAttribute("tableName", qrSession.getTable().getDisplayName());
        model.addAttribute("tableCapacity", qrSession.getTable().getCapacity());
        model.addAttribute("sessionStart", qrSession.getCreatedAt());
        model.addAttribute("cartCount", cartCount);
        model.addAttribute("activeOrders", activeOrders);

        // Customer account (if logged in)
        UUID custId = (UUID) session.getAttribute(CustomerAuthController.SESSION_KEY + "_" + token);
        if (custId != null) {
            customerAccountService.findById(custId).ifPresent(acc -> {
                model.addAttribute("customer", acc);
                model.addAttribute("redeemableTL", acc.getRedeemableAmount());
            });
        }

        return "customer/account";
    }
}
