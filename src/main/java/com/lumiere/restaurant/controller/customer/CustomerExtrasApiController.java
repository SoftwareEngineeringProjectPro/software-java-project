package com.lumiere.restaurant.controller.customer;

import com.lumiere.restaurant.service.MenuService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Public REST endpoint for loading menu item extras.
 * Placed under /customer/** so no authentication is required.
 */
@RestController
@RequestMapping("/customer/api")
public class CustomerExtrasApiController {

    private final MenuService menuService;

    public CustomerExtrasApiController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("/items/{itemId}/extras")
    public ResponseEntity<List<Map<String, Object>>> getExtras(@PathVariable UUID itemId) {
        var extras = menuService.getExtrasForItem(itemId);
        List<Map<String, Object>> result = extras.stream().map(e -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", e.getId().toString());
            m.put("name", e.getName());
            m.put("description", e.getDescription() != null ? e.getDescription() : "");
            m.put("priceSurcharge", e.getPriceSurcharge().toPlainString());
            return m;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }
}
