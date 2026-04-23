package com.lumiere.restaurant.controller.customer;

import com.lumiere.restaurant.domain.dao.QrSessionDao;
import com.lumiere.restaurant.domain.entity.QrSession;
import com.lumiere.restaurant.dto.CartDto;
import com.lumiere.restaurant.service.CategoryService;
import com.lumiere.restaurant.service.MenuService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Customer menu browsing — validates QR session token and renders menu.
 */
@Controller
@RequestMapping("/customer")
public class MenuController {

    private final QrSessionDao qrSessionDao;
    private final MenuService menuService;
    private final CategoryService categoryService;

    public MenuController(QrSessionDao qrSessionDao,
                          MenuService menuService,
                          CategoryService categoryService) {
        this.qrSessionDao = qrSessionDao;
        this.menuService = menuService;
        this.categoryService = categoryService;
    }

    @GetMapping("/menu")
    public String menu(@RequestParam(required = false) String token,
                       @RequestParam(required = false) UUID category,
                       @RequestParam(required = false) String q,
                       HttpSession session,
                       Model model) {

        if (token == null || token.isBlank()) {
            model.addAttribute("errorTitle", "No QR Code");
            model.addAttribute("errorMessage", "Please scan the QR code at your table to access the menu.");
            return "customer/session-error";
        }

        QrSession qrSession = qrSessionDao.findActiveByToken(token)
                .filter(QrSession::isValid)
                .orElse(null);

        if (qrSession == null) {
            model.addAttribute("errorTitle", "Invalid QR Code");
            model.addAttribute("errorMessage", "This QR code is not valid or has been deactivated. Please ask staff to regenerate the QR code for your table.");
            return "customer/session-error";
        }

        // Store token in HTTP session for cart operations
        session.setAttribute("qrToken", token);

        var menuItems = (q != null && !q.isBlank())
                ? menuService.search(q)
                : (category != null ? menuService.findAvailableByCategory(category) : menuService.findAvailable());

        CartDto cart = (CartDto) session.getAttribute("cart_" + token);
        int cartCount = cart != null ? cart.getTotalItemCount() : 0;

        // Build itemId → quantity map so JS can render inline steppers on page load
        Map<String, Integer> cartQuantities = new HashMap<>();
        if (cart != null) {
            for (CartDto.CartItemDto ci : cart.getCartItems()) {
                cartQuantities.put(ci.getMenuItemId().toString(), ci.getQuantity());
            }
        }

        model.addAttribute("menuItems", menuItems);
        model.addAttribute("categories", categoryService.findActiveCategories());
        model.addAttribute("sessionToken", token);
        model.addAttribute("tableNumber", qrSession.getTable().getTableNumber());
        model.addAttribute("tableName", qrSession.getTable().getDisplayName());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("searchQuery", q);
        model.addAttribute("cartCount", cartCount);
        model.addAttribute("cartQuantities", cartQuantities);
        return "customer/menu";
    }
}
