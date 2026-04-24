package com.lumiere.restaurant.controller.customer;

import com.lumiere.restaurant.domain.dao.QrSessionDao;
import com.lumiere.restaurant.domain.entity.MenuItem;
import com.lumiere.restaurant.domain.entity.QrSession;
import com.lumiere.restaurant.domain.entity.RestaurantTable;
import com.lumiere.restaurant.dto.CartDto;
import com.lumiere.restaurant.service.CustomerAccountService;
import com.lumiere.restaurant.service.MenuService;
import com.lumiere.restaurant.service.OrderService;
import com.lumiere.restaurant.service.TableService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.UUID;

/**
 * Customer cart operations — view cart, add/update items, place order.
 */
@Controller
@RequestMapping("/customer")
public class CartController {

    private final MenuService menuService;
    private final OrderService orderService;
    private final QrSessionDao qrSessionDao;
    private final TableService tableService;
    private final CustomerAccountService customerAccountService;

    public CartController(MenuService menuService,
                          OrderService orderService,
                          QrSessionDao qrSessionDao,
                          TableService tableService,
                          CustomerAccountService customerAccountService) {
        this.menuService = menuService;
        this.orderService = orderService;
        this.qrSessionDao = qrSessionDao;
        this.tableService = tableService;
        this.customerAccountService = customerAccountService;
    }

    @GetMapping("/cart")
    public String viewCart(@RequestParam String token, HttpSession session, Model model) {
        QrSession qrSession = qrSessionDao.findActiveByToken(token)
                .filter(QrSession::isValid).orElse(null);
        if (qrSession == null) return "redirect:/customer/menu?token=" + token;

        CartDto cart = getOrCreateCart(session, token);
        model.addAttribute("cart", cart);
        model.addAttribute("sessionToken", token);
        model.addAttribute("tableNumber", qrSession.getTable().getTableNumber());
        model.addAttribute("tableName", qrSession.getTable().getDisplayName());

        // Pass customer points info if logged in
        UUID custId = (UUID) session.getAttribute(CustomerAuthController.SESSION_KEY + "_" + token);
        if (custId != null) {
            customerAccountService.findById(custId).ifPresent(acc -> {
                model.addAttribute("customerPoints", acc.getPoints());
                model.addAttribute("redeemableTL", acc.getRedeemableAmount());
            });
        }
        return "customer/cart";
    }

    @PostMapping("/cart/add")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addToCart(
            @RequestParam String token,
            @RequestParam UUID menuItemId,
            @RequestParam(defaultValue = "1") int quantity,
            HttpSession session) {

        MenuItem item = menuService.findById(menuItemId).orElse(null);
        if (item == null || !item.isAvailable()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Item not available"));
        }

        CartDto cart = getOrCreateCart(session, token);
        cart.addItem(item.getId(), item.getName(), item.getPrice(), quantity);
        session.setAttribute("cart_" + token, cart);

        int itemQty = cart.getCartItems().stream()
                .filter(ci -> ci.getMenuItemId().equals(menuItemId))
                .findFirst()
                .map(CartDto.CartItemDto::getQuantity)
                .orElse(0);

        return ResponseEntity.ok(Map.of("cartCount", cart.getTotalItemCount(), "itemQty", itemQty));
    }

    @PostMapping("/cart/decrease")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> decreaseCart(
            @RequestParam String token,
            @RequestParam UUID menuItemId,
            HttpSession session) {

        CartDto cart = getOrCreateCart(session, token);
        int currentQty = cart.getCartItems().stream()
                .filter(ci -> ci.getMenuItemId().equals(menuItemId))
                .findFirst()
                .map(CartDto.CartItemDto::getQuantity)
                .orElse(0);

        if (currentQty <= 1) {
            cart.removeItem(menuItemId);
        } else {
            cart.updateQuantity(menuItemId, currentQty - 1);
        }
        session.setAttribute("cart_" + token, cart);

        int newQty = Math.max(0, currentQty - 1);
        return ResponseEntity.ok(Map.of("cartCount", cart.getTotalItemCount(), "itemQty", newQty));
    }

    @PostMapping("/cart/update")
    public String updateCart(@RequestParam String token,
                             @RequestParam UUID menuItemId,
                             @RequestParam int quantity,
                             HttpSession session) {
        CartDto cart = getOrCreateCart(session, token);
        cart.updateQuantity(menuItemId, quantity);
        session.setAttribute("cart_" + token, cart);
        return "redirect:/customer/cart?token=" + token;
    }

    @PostMapping("/order/place")
    public String placeOrder(@RequestParam String token,
                             @RequestParam(required = false) String notes,
                             @RequestParam(required = false, defaultValue = "false") boolean redeemPoints,
                             HttpSession session,
                             RedirectAttributes ra) {
        CartDto cart = getOrCreateCart(session, token);
        if (cart.isEmpty()) {
            ra.addFlashAttribute("errorMsg", "Your cart is empty.");
            return "redirect:/customer/cart?token=" + token;
        }

        // Apply loyalty points discount if requested
        UUID custId = (UUID) session.getAttribute(CustomerAuthController.SESSION_KEY + "_" + token);
        java.math.BigDecimal appliedDiscount = java.math.BigDecimal.ZERO;
        if (redeemPoints && custId != null) {
            appliedDiscount = customerAccountService.redeemPoints(custId, cart.getTotal());
            cart.setDiscountAmount(appliedDiscount);
        }

        try {
            var order = orderService.placeOrder(token, cart, notes);
            session.removeAttribute("cart_" + token);
            session.setAttribute("lastOrderId_" + token, order.getId());

            // Award loyalty points on net amount if customer is logged in
            if (custId != null && order.getTotalAmount() != null) {
                customerAccountService.awardPoints(custId, order.getTotalAmount());
                int earned = order.getTotalAmount().intValue();
                if (earned > 0) ra.addFlashAttribute("pointsEarned", earned);
            }
            if (appliedDiscount.compareTo(java.math.BigDecimal.ZERO) > 0) {
                ra.addFlashAttribute("discountApplied", appliedDiscount);
            }

            return "redirect:/customer/review?token=" + token;
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Order failed: " + e.getMessage());
            return "redirect:/customer/cart?token=" + token;
        }
    }

    /** Customer taps "Call Waiter" — sets the waiterCalled flag on the table. */
    @PostMapping("/call-waiter")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> callWaiter(
            @RequestParam String token) {
        QrSession qrSession = qrSessionDao.findActiveByToken(token)
                .filter(QrSession::isValid).orElse(null);
        if (qrSession == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid session"));
        }
        RestaurantTable table = qrSession.getTable();
        table.setWaiterCalled(true);
        tableService.save(table);
        return ResponseEntity.ok(Map.of("success", true));
    }

    private CartDto getOrCreateCart(HttpSession session, String token) {
        CartDto cart = (CartDto) session.getAttribute("cart_" + token);
        if (cart == null) {
            cart = new CartDto();
            cart.setSessionToken(token);
        }
        return cart;
    }
}
