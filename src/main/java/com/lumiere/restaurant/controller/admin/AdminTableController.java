package com.lumiere.restaurant.controller.admin;

import com.lumiere.restaurant.domain.dao.OrderDao;
import com.lumiere.restaurant.domain.dao.QrSessionDao;
import com.lumiere.restaurant.domain.entity.Order;
import com.lumiere.restaurant.domain.entity.RestaurantTable;
import com.lumiere.restaurant.domain.enums.OrderStatus;
import com.lumiere.restaurant.service.QrCodeService;
import com.lumiere.restaurant.service.TableService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Admin table management — CRUD, QR generation, status reset, activity tracking.
 */
@Controller
@RequestMapping("/admin/tables")
public class AdminTableController {

    private final TableService tableService;
    private final QrCodeService qrCodeService;
    private final QrSessionDao qrSessionDao;
    private final OrderDao orderDao;

    public AdminTableController(TableService tableService, QrCodeService qrCodeService,
                                QrSessionDao qrSessionDao, OrderDao orderDao) {
        this.tableService = tableService;
        this.qrCodeService = qrCodeService;
        this.qrSessionDao = qrSessionDao;
        this.orderDao = orderDao;
    }

    /** Returns the active QR session token for a table (used by the Link modal). */
    @GetMapping("/{id}/token")
    @ResponseBody
    public ResponseEntity<String> getActiveToken(@PathVariable UUID id) {
        return tableService.findById(id)
                .map(table -> {
                    var sessions = qrSessionDao.findActiveByTable(table);
                    if (sessions.isEmpty()) return ResponseEntity.ok("");
                    return ResponseEntity.ok(sessions.get(0).getSessionToken());
                })
                .orElse(ResponseEntity.ok(""));
    }

    @GetMapping("/{id}")
    public String tableDetail(@PathVariable UUID id, Model model) {
        var tableOpt = tableService.findById(id);
        if (tableOpt.isEmpty()) return "redirect:/admin/tables";

        RestaurantTable table = tableOpt.get();
<<<<<<< HEAD
        List<Order> allOrders = orderDao.findByTable(table);
        List<Order> activeOrders = allOrders.stream()
=======

        // Fetch active QR session — all order lists are scoped to it so that
        // orders from previous sessions never bleed through (active, bill, or history).
        var sessions = qrSessionDao.findActiveByTable(table);
        String activeToken = sessions.isEmpty() ? null : sessions.get(0).getSessionToken();

        // Load only orders that belong to the current session (empty list if no session)
        List<Order> sessionOrders = sessions.isEmpty()
                ? Collections.emptyList()
                : orderDao.findBySession(sessions.get(0));

        List<Order> activeOrders = sessionOrders.stream()
>>>>>>> 9804a04 (Feature: Payment panel with German-style partial payments and session-based order scope)
                .filter(o -> o.getStatus() != OrderStatus.CANCELLED
                          && o.getStatus() != OrderStatus.SERVED
                          && o.getStatus() != OrderStatus.PAID)
                .collect(Collectors.toList());
<<<<<<< HEAD
        List<Order> orderHistory = allOrders.stream()
=======

        List<Order> orderHistory = sessionOrders.stream()
>>>>>>> 9804a04 (Feature: Payment panel with German-style partial payments and session-based order scope)
                .filter(o -> o.getStatus() == OrderStatus.PAID
                          || o.getStatus() == OrderStatus.CANCELLED)
                .collect(Collectors.toList());

<<<<<<< HEAD
        // active QR session token for link display
        var sessions = qrSessionDao.findActiveByTable(table);
        String activeToken = sessions.isEmpty() ? null : sessions.get(0).getSessionToken();

        // Bill panel: only SERVED (delivered but not yet paid) orders.
        // PAID orders are historical — they won't re-appear in the next session's bill.
        List<Order> billOrders = allOrders.stream()
=======
        // Bill panel: only SERVED (delivered but not yet paid) orders — current session only
        List<Order> billOrders = sessionOrders.stream()
>>>>>>> 9804a04 (Feature: Payment panel with German-style partial payments and session-based order scope)
                .filter(o -> o.getStatus() == OrderStatus.SERVED)
                .collect(Collectors.toList());

        BigDecimal billTotal = billOrders.stream()
                .map(o -> o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        model.addAttribute("table", table);
        model.addAttribute("activeOrders", activeOrders);
        model.addAttribute("orderHistory", orderHistory);
        model.addAttribute("activeToken", activeToken);
        model.addAttribute("billOrders", billOrders);
        model.addAttribute("billTotal", billTotal);
        model.addAttribute("activePage", "tables");
        return "admin/table-detail";
    }

    @GetMapping
    public String tables(Model model) {
        List<RestaurantTable> tables = tableService.findAll();

        // Build per-table map of active orders (PENDING / PREPARING / READY only)
        Map<UUID, List<Order>> tableOrders = new LinkedHashMap<>();
        for (RestaurantTable t : tables) {
            List<Order> active = orderDao.findByTable(t).stream()
                    .filter(o -> o.getStatus() != OrderStatus.CANCELLED
                              && o.getStatus() != OrderStatus.SERVED)
                    .collect(Collectors.toList());
            tableOrders.put(t.getId(), active);
        }

        model.addAttribute("tables", tables);
        model.addAttribute("tableOrders", tableOrders);
        model.addAttribute("activePage", "tables");
        return "admin/tables";
    }

    @PostMapping
    public String createTable(@RequestParam Integer tableNumber,
                              @RequestParam(required = false) String name,
                              @RequestParam(defaultValue = "4") Integer capacity,
                              RedirectAttributes ra) {
        try {
            RestaurantTable t = tableService.createTable(tableNumber, name, capacity);
            ra.addFlashAttribute("successMsg", t.getDisplayName() + " oluşturuldu.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Hata: " + e.getMessage());
        }
        return "redirect:/admin/tables";
    }

    @PostMapping("/{id}/qr")
    public String generateQr(@PathVariable UUID id, RedirectAttributes ra) {
        try {
            qrCodeService.generateQrForTable(id);
            ra.addFlashAttribute("successMsg", "QR code generated successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Failed to generate QR: " + e.getMessage());
        }
        return "redirect:/admin/tables";
    }

    /** Marks a single SERVED order as PAID (split-bill per-person payment). */
    @PostMapping("/{id}/orders/{orderId}/pay")
    public String payOrder(@PathVariable UUID id,
                           @PathVariable UUID orderId,
                           RedirectAttributes ra) {
        try {
            BigDecimal total = tableService.payOrder(orderId);
            ra.addFlashAttribute("successMsg",
                    "Sipariş ödendi. Tutar: ₺" + total);
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Hata: " + e.getMessage());
        }
        return "redirect:/admin/tables/" + id;
    }

<<<<<<< HEAD
=======
    /**
     * German-style partial payment — pays for specific quantities of specific order items.
     * Reads all request params named {@code qty_{uuid}} to build the item-quantity map.
     */
    @PostMapping("/{id}/split-pay")
    public String splitPay(@PathVariable UUID id,
                           @RequestParam(defaultValue = "0") BigDecimal discountAmount,
                           @RequestParam(defaultValue = "cash") String paymentMethod,
                           @RequestParam Map<String, String> allParams,
                           RedirectAttributes ra) {
        Map<UUID, Integer> itemQtys = new HashMap<>();
        for (Map.Entry<String, String> e : allParams.entrySet()) {
            if (e.getKey().startsWith("qty_")) {
                try {
                    UUID itemId = UUID.fromString(e.getKey().substring(4));
                    int qty = Integer.parseInt(e.getValue());
                    if (qty > 0) itemQtys.put(itemId, qty);
                } catch (Exception ignored) {}
            }
        }
        if (itemQtys.isEmpty()) {
            ra.addFlashAttribute("errorMsg", "Please enter a quantity greater than 0 for at least one item.");
            return "redirect:/admin/tables/" + id;
        }
        try {
            BigDecimal net = tableService.splitPay(id, itemQtys, discountAmount);
            String methodLabel = switch (paymentMethod) {
                case "card"  -> "Card";
                case "other" -> "Other";
                default      -> "Cash";
            };
            ra.addFlashAttribute("successMsg",
                    "Payment processed (" + methodLabel + "). Amount: ₺" + net);
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Payment error: " + e.getMessage());
        }
        return "redirect:/admin/tables/" + id;
    }

>>>>>>> 9804a04 (Feature: Payment panel with German-style partial payments and session-based order scope)
    @PostMapping("/{id}/checkout")
    public String checkout(@PathVariable UUID id,
                           @RequestParam(defaultValue = "0") BigDecimal discountAmount,
                           @RequestParam(defaultValue = "cash") String paymentMethod,
                           RedirectAttributes ra) {
        try {
            BigDecimal net = tableService.checkout(id, discountAmount);
            String methodLabel = switch (paymentMethod) {
                case "card"  -> "Kart";
                case "other" -> "Diğer";
                default      -> "Nakit";
            };
            ra.addFlashAttribute("successMsg",
                    "Ödeme tamamlandı (" + methodLabel + "). Net tutar: ₺" + net + ". Masa sıfırlandı.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Ödeme işlemi başarısız: " + e.getMessage());
        }
        return "redirect:/admin/tables";
    }

    @PostMapping("/{id}/reset")
    public String resetTable(@PathVariable UUID id, RedirectAttributes ra) {
        try {
            tableService.resetTable(id);
            ra.addFlashAttribute("successMsg", "Table reset to EMPTY.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Error: " + e.getMessage());
        }
        return "redirect:/admin/tables";
    }

    @PostMapping("/{id}/edit")
    public String editTable(@PathVariable UUID id,
                            @RequestParam Integer tableNumber,
                            @RequestParam(required = false) String name,
                            @RequestParam(defaultValue = "4") Integer capacity,
                            RedirectAttributes ra) {
        try {
            RestaurantTable t = tableService.updateTable(id, tableNumber, name, capacity);
            ra.addFlashAttribute("successMsg", t.getDisplayName() + " güncellendi.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Güncelleme hatası: " + e.getMessage());
        }
        return "redirect:/admin/tables";
    }

    /** Clears the waiter-called flag — admin has acknowledged the request. */
    @PostMapping("/{id}/dismiss-waiter")
    public String dismissWaiter(@PathVariable UUID id, RedirectAttributes ra) {
        tableService.findById(id).ifPresent(t -> {
            t.setWaiterCalled(false);
            tableService.save(t);
        });
        return "redirect:/admin/tables";
    }

    @PostMapping("/{id}/delete")
    public String deleteTable(@PathVariable UUID id, RedirectAttributes ra) {
        try {
            tableService.delete(id);
            ra.addFlashAttribute("successMsg", "Table deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Cannot delete table: " + e.getMessage());
        }
        return "redirect:/admin/tables";
    }
}
