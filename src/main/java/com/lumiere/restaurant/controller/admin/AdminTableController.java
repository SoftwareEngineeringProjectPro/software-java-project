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

import com.lumiere.restaurant.domain.entity.OrderItem;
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
        List<Order> allOrders = orderDao.findByTable(table);
        List<Order> activeOrders = allOrders.stream()
                .filter(o -> o.getStatus() != OrderStatus.CANCELLED
                          && o.getStatus() != OrderStatus.SERVED)
                .collect(Collectors.toList());
        List<Order> orderHistory = allOrders.stream()
                .filter(o -> o.getStatus() == OrderStatus.SERVED
                          || o.getStatus() == OrderStatus.CANCELLED)
                .collect(Collectors.toList());

        // active QR session token for link display
        var sessions = qrSessionDao.findActiveByTable(table);
        String activeToken = sessions.isEmpty() ? null : sessions.get(0).getSessionToken();

        // Flatten items from ALL non-cancelled orders (active + served) for the receipt panel.
        // SERVED orders must be included so the bill stays visible when table is in PAYMENT status.
        List<OrderItem> billItems = allOrders.stream()
                .filter(o -> o.getStatus() != OrderStatus.CANCELLED)
                .flatMap(o -> o.getItems().stream())
                .collect(Collectors.toList());

        BigDecimal billSubtotal = billItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal billVat = billSubtotal.multiply(new BigDecimal("0.08"))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal billTotal = billSubtotal.add(billVat);

        model.addAttribute("table", table);
        model.addAttribute("activeOrders", activeOrders);
        model.addAttribute("orderHistory", orderHistory);
        model.addAttribute("activeToken", activeToken);
        model.addAttribute("billItems", billItems);
        model.addAttribute("billSubtotal", billSubtotal);
        model.addAttribute("billVat", billVat);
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
