package com.lumiere.restaurant.controller.customer;

import com.lumiere.restaurant.domain.dao.QrSessionDao;
import com.lumiere.restaurant.domain.entity.QrSession;
import com.lumiere.restaurant.domain.entity.RestaurantTable;
import com.lumiere.restaurant.dto.CartDto;
import com.lumiere.restaurant.service.CategoryService;
import com.lumiere.restaurant.service.MenuService;
import com.lumiere.restaurant.service.TableService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.List;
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
    private final TableService tableService;

    public MenuController(QrSessionDao qrSessionDao,
                          MenuService menuService,
                          CategoryService categoryService,
                          TableService tableService) {
        this.qrSessionDao = qrSessionDao;
        this.menuService = menuService;
        this.categoryService = categoryService;
        this.tableService = tableService;
    }

    /**
     * Permanent QR entry point — called when a customer scans the table's QR code.
     *
     * <p>The QR now encodes {@code /customer/scan?t=<tableId>} (stable forever).
     * This endpoint lazily finds or creates the active QrSession for the table and
     * redirects to the menu with the session token.
     *
     * <p>Security: if the HTTP session already carries a {@code qrToken} from a
     * <em>different</em> session (e.g., table was reset and a new customer sits down
     * on the same device), the previous customer's account login is cleared to prevent
     * account sharing between consecutive diners.
     */
    @GetMapping("/scan")
    public String scan(@RequestParam("t") UUID tableId,
                       HttpSession httpSession,
                       Model model) {

        RestaurantTable table = tableService.findById(tableId).orElse(null);
        if (table == null) {
            model.addAttribute("errorTitle", "Table Not Found");
            model.addAttribute("errorMessage", "This QR code does not match any table. Please ask staff for help.");
            return "customer/session-error";
        }

        // Get the current active session, or create a fresh one if the table was just reset
        List<QrSession> active = qrSessionDao.findActiveByTable(table);
        QrSession qrSession;
        if (active.isEmpty()) {
            String newToken = UUID.randomUUID().toString().replace("-", "");
            qrSession = new QrSession(table, newToken, null);
            qrSessionDao.save(qrSession);
        } else {
            qrSession = active.get(0);
        }

        String newToken = qrSession.getSessionToken();

        // If this device previously used a DIFFERENT session token (e.g., the table was
        // reset and a new session was created), clear the previous customer's login so
        // the next diner cannot accidentally use the previous guest's account.
        String prevToken = (String) httpSession.getAttribute("qrToken");
        if (prevToken != null && !prevToken.equals(newToken)) {
            httpSession.removeAttribute(CustomerAuthController.SESSION_KEY + "_" + prevToken);
            httpSession.removeAttribute("cart_" + prevToken);
        }

        return "redirect:/customer/menu?token=" + newToken;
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
            model.addAttribute("errorTitle", "Session Expired");
            model.addAttribute("errorMessage", "This session link is no longer active. Please scan the QR code on your table again to get a fresh link.");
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
