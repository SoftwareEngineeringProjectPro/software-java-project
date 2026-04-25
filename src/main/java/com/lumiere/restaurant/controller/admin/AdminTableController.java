package com.lumiere.restaurant.controller.admin;

import com.lumiere.restaurant.domain.dao.OrderDao;
import com.lumiere.restaurant.domain.dao.QrSessionDao;
import com.lumiere.restaurant.domain.entity.Order;
import com.lumiere.restaurant.domain.entity.RestaurantTable;
import com.lumiere.restaurant.domain.enums.OrderStatus;
import com.lumiere.restaurant.service.QrCodeService;
import com.lumiere.restaurant.service.TableService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.lumiere.restaurant.service.CustomerAccountService;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Admin table management — CRUD, QR generation, status reset, activity
 * tracking.
 */
@Controller
@RequestMapping("/admin/tables")
public class AdminTableController {

    private final TableService tableService;
    private final QrCodeService qrCodeService;
    private final QrSessionDao qrSessionDao;
    private final OrderDao orderDao;
    private final CustomerAccountService customerAccountService;

    public AdminTableController(TableService tableService, QrCodeService qrCodeService,
            QrSessionDao qrSessionDao, OrderDao orderDao, CustomerAccountService customerAccountService) {
        this.tableService = tableService;
        this.qrCodeService = qrCodeService;
        this.qrSessionDao = qrSessionDao;
        this.orderDao = orderDao;
        this.customerAccountService = customerAccountService;
    }

    @GetMapping("/customer-lookup")
    @ResponseBody
    public ResponseEntity<?> lookupCustomer(@RequestParam String query) {
        try {
            return customerAccountService.findByEmailOrPhone(query)
                    .map(acc -> {
                        Map<String, Object> data = new HashMap<>();
                        data.put("id", acc.getId());
                        data.put("name", acc.getName());
                        data.put("points", acc.getPoints() != null ? acc.getPoints() : 0);
                        data.put("redeemableAmount", acc.getRedeemableAmount());
                        return ResponseEntity.ok(data);
                    })
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    /** Returns the active QR session token for a table (used by the Link modal). */
    @GetMapping("/{id}/token")
    @ResponseBody
    public ResponseEntity<String> getActiveToken(@PathVariable UUID id) {
        return tableService.findById(id)
                .map(table -> {
                    var sessions = qrSessionDao.findActiveByTable(table);
                    if (sessions.isEmpty())
                        return ResponseEntity.ok("");
                    return ResponseEntity.ok(sessions.get(0).getSessionToken());
                })
                .orElse(ResponseEntity.ok(""));
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public String tableDetail(@PathVariable UUID id, Model model) {
        try {
            var tableOpt = tableService.findById(id);
            if (tableOpt.isEmpty())
                return "redirect:/admin/tables";

            RestaurantTable table = tableOpt.get();
            if (table.getStatus() == null) {
                table.setStatus(com.lumiere.restaurant.domain.enums.TableStatus.EMPTY);
            }

            // Fetch active QR session — all order lists are scoped to it
            var sessions = qrSessionDao.findActiveByTable(table);
            String activeToken = sessions.isEmpty() ? null : sessions.get(0).getSessionToken();

            // Load only orders that belong to the current session (empty list if no
            // session)
            List<Order> sessionOrders = sessions.isEmpty()
                    ? Collections.emptyList()
                    : orderDao.findBySession(sessions.get(0));

            // Eagerly load items to avoid LazyInitializationException in the view
            sessionOrders.forEach(o -> o.getItems().size());

            List<Order> activeOrders = sessionOrders.stream()
                    .filter(o -> o.getStatus() != OrderStatus.CANCELLED
                            && o.getStatus() != OrderStatus.SERVED
                            && o.getStatus() != OrderStatus.PAID)
                    .collect(Collectors.toList());

            List<Order> orderHistory = sessionOrders.stream()
                    .filter(o -> (o.getStatus() == OrderStatus.PAID || o.getStatus() == OrderStatus.CANCELLED)
                            && !o.getItems().isEmpty())
                    .collect(Collectors.toList());

            // Bill panel: only SERVED (delivered but not yet paid) orders
            List<Order> billOrders = sessionOrders.stream()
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
        } catch (Exception e) {
            e.printStackTrace(); // Log to console
            model.addAttribute("errorMsg", "Error loading table details: " + e.getMessage());
            return "admin/tables"; // Redirect back to list on failure
        }
    }

    @GetMapping
    public String tables(Model model) {
        List<RestaurantTable> tables = tableService.findAll();

        // Build per-table map — only orders from the CURRENT active QR session
        // so that orders from previous sessions never bleed through after
        // reset/checkout.
        Map<UUID, List<Order>> tableOrders = new LinkedHashMap<>();
        for (RestaurantTable t : tables) {
            var sessions = qrSessionDao.findActiveByTable(t);
            List<Order> active;
            if (sessions.isEmpty()) {
                active = Collections.emptyList();
            } else {
                active = orderDao.findBySession(sessions.get(0)).stream()
                        .filter(o -> o.getStatus() != OrderStatus.CANCELLED
                                && o.getStatus() != OrderStatus.SERVED
                                && o.getStatus() != OrderStatus.PAID)
                        .collect(Collectors.toList());
            }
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
            ra.addFlashAttribute("successMsg", t.getDisplayName() + " created.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("errorMsg",
                    "Table number " + tableNumber + " is already in use. Please choose a different number.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Error: " + e.getMessage());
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
        return "redirect:/admin/tables/" + id;
    }

    /** Marks a single SERVED order as PAID (split-bill per-person payment). */
    @PostMapping("/{id}/orders/{orderId}/pay")
    public String payOrder(@PathVariable UUID id,
            @PathVariable UUID orderId,
            RedirectAttributes ra) {
        try {
            BigDecimal total = tableService.payOrder(orderId);
            ra.addFlashAttribute("successMsg",
                    "Order paid. Amount: $" + total);
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Error: " + e.getMessage());
        }
        return "redirect:/admin/tables/" + id;
    }

    /**
     * German-style partial payment — pays for specific quantities of specific order
     * items.
     * Reads all request params named {@code qty_{uuid}} to build the item-quantity
     * map.
     */
    @PostMapping("/{id}/split-pay")
    public String splitPay(@PathVariable UUID id,
            @RequestParam(defaultValue = "0") BigDecimal discountAmount,
            @RequestParam(required = false) UUID customerId,
            @RequestParam(defaultValue = "cash") String paymentMethod,
            @RequestParam Map<String, String> allParams,
            RedirectAttributes ra) {
        Map<UUID, Integer> itemQtys = new HashMap<>();
        for (Map.Entry<String, String> e : allParams.entrySet()) {
            if (e.getKey().startsWith("qty_")) {
                try {
                    UUID itemId = UUID.fromString(e.getKey().substring(4));
                    int qty = Integer.parseInt(e.getValue());
                    if (qty > 0)
                        itemQtys.put(itemId, qty);
                } catch (Exception ignored) {
                }
            }
        }
        if (itemQtys.isEmpty()) {
            ra.addFlashAttribute("errorMsg", "Please enter a quantity greater than 0 for at least one item.");
            return "redirect:/admin/tables/" + id;
        }
        try {
            BigDecimal net = tableService.splitPay(id, itemQtys, discountAmount, customerId);
            String methodLabel = switch (paymentMethod) {
                case "card" -> "Card";
                case "other" -> "Other";
                default -> "Cash";
            };
            ra.addFlashAttribute("successMsg",
                    "Payment processed (" + methodLabel + "). Amount: $" + net);
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Payment error: " + e.getMessage());
        }
        return "redirect:/admin/tables/" + id;
    }

    @PostMapping("/{id}/checkout")
    public String checkout(@PathVariable UUID id,
            @RequestParam(defaultValue = "0") BigDecimal discountAmount,
            @RequestParam(required = false) UUID customerId,
            @RequestParam(defaultValue = "cash") String paymentMethod,
            RedirectAttributes ra) {
        try {
            BigDecimal net = tableService.checkout(id, discountAmount, customerId);
            String methodLabel = switch (paymentMethod) {
                case "card" -> "Card";
                case "other" -> "Other";
                default -> "Cash";
            };
            ra.addFlashAttribute("successMsg",
                    "Payment completed (" + methodLabel + "). Net amount: $" + net + ". Table reset.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Payment failed: " + e.getMessage());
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
            ra.addFlashAttribute("successMsg", t.getDisplayName() + " updated.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("errorMsg",
                    "Table number " + tableNumber + " is already in use. Please choose a different number.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Update error: " + e.getMessage());
        }
        return "redirect:/admin/tables/" + id;
    }

    /** Clears the waiter-called flag — admin has acknowledged the request. */
    @PostMapping("/{id}/dismiss-waiter")
    public String dismissWaiter(@PathVariable UUID id, RedirectAttributes ra) {
        tableService.findById(id).ifPresent(t -> {
            t.setWaiterCalled(false);
            tableService.save(t);
        });
        return "redirect:/admin/tables/" + id;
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

    /** Updates an order status and redirects back to the table detail. */
    @PostMapping("/{id}/orders/{orderId}/status")
    public String updateOrderStatus(@PathVariable UUID id,
            @PathVariable UUID orderId,
            @RequestParam OrderStatus status,
            RedirectAttributes ra) {
        try {
            orderDao.updateStatus(orderId, status);
            ra.addFlashAttribute("successMsg", "Order updated to " + status.getDisplayName());
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Error updating order: " + e.getMessage());
        }
        return "redirect:/admin/tables/" + id;
    }
}
