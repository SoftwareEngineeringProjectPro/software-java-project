package com.lumiere.restaurant.controller.admin;

import com.lumiere.restaurant.service.CategoryService;
import com.lumiere.restaurant.service.MenuService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Admin menu management — category and menu item CRUD, availability toggle.
 */
@Controller
@RequestMapping("/admin/menu")
public class AdminMenuController {

    private final MenuService menuService;
    private final CategoryService categoryService;

    public AdminMenuController(MenuService menuService, CategoryService categoryService) {
        this.menuService = menuService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String menu(Model model) {
        model.addAttribute("menuItems", menuService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("activePage", "menu");
        return "admin/menu";
    }

    // --- Category endpoints ---

    @PostMapping("/categories")
    public String createCategory(@RequestParam String name,
                                 @RequestParam(required = false) String imageUrl,
                                 @RequestParam(defaultValue = "0") Integer displayOrder,
                                 RedirectAttributes ra) {
        try {
            categoryService.createCategory(name, imageUrl, displayOrder);
            ra.addFlashAttribute("successMsg", "Category '" + name + "' created.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Error: " + e.getMessage());
        }
        return "redirect:/admin/menu";
    }

    @PostMapping("/categories/{id}/toggle")
    public String toggleCategory(@PathVariable UUID id, RedirectAttributes ra) {
        categoryService.toggleActive(id);
        ra.addFlashAttribute("successMsg", "Category visibility updated.");
        return "redirect:/admin/menu";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable UUID id, RedirectAttributes ra) {
        try {
            categoryService.delete(id);
            ra.addFlashAttribute("successMsg", "Category deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Cannot delete category: " + e.getMessage());
        }
        return "redirect:/admin/menu";
    }

    // --- Menu item endpoints ---

    @PostMapping("/items")
    public String createItem(@RequestParam UUID categoryId,
                             @RequestParam String name,
                             @RequestParam(required = false) String description,
                             @RequestParam BigDecimal price,
                             @RequestParam(required = false) String imageUrl,
                             @RequestParam(required = false) String ingredients,
                             @RequestParam(required = false) String allergens,
                             RedirectAttributes ra) {
        try {
            menuService.createItem(categoryId, name, description, price, imageUrl, ingredients, allergens);
            ra.addFlashAttribute("successMsg", "Menu item '" + name + "' added.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Error: " + e.getMessage());
        }
        return "redirect:/admin/menu";
    }

<<<<<<< HEAD
=======
    @PostMapping("/items/{id}/update")
    public String updateItem(@PathVariable UUID id,
                             @RequestParam String name,
                             @RequestParam(required = false) String description,
                             @RequestParam BigDecimal price,
                             @RequestParam(required = false) String imageUrl,
                             @RequestParam(required = false) String ingredients,
                             @RequestParam(required = false) String allergens,
                             RedirectAttributes ra) {
        try {
            menuService.updateItem(id, name, description,
                                   price, imageUrl, ingredients, allergens);
            ra.addFlashAttribute("successMsg", "Item updated.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Error: " + e.getMessage());
        }
        return "redirect:/admin/menu";
    }

>>>>>>> 9804a04 (Feature: Payment panel with German-style partial payments and session-based order scope)
    @PostMapping("/items/{id}/toggle")
    public String toggleItem(@PathVariable UUID id, RedirectAttributes ra) {
        menuService.toggleAvailability(id);
        ra.addFlashAttribute("successMsg", "Item availability updated.");
        return "redirect:/admin/menu";
    }

    @PostMapping("/items/{id}/delete")
    public String deleteItem(@PathVariable UUID id, RedirectAttributes ra) {
        try {
            menuService.delete(id);
            ra.addFlashAttribute("successMsg", "Item deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Cannot delete item: " + e.getMessage());
        }
        return "redirect:/admin/menu";
    }

    // --- Extras endpoints ---

    @PostMapping("/items/{itemId}/extras")
    public String addExtra(@PathVariable UUID itemId,
                           @RequestParam String name,
                           @RequestParam(required = false) String description,
                           @RequestParam BigDecimal priceSurcharge,
                           RedirectAttributes ra) {
        try {
            menuService.addExtra(itemId, name, description, priceSurcharge);
            ra.addFlashAttribute("successMsg", "Extra '" + name + "' eklendi.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Hata: " + e.getMessage());
        }
        return "redirect:/admin/menu";
    }

    @PostMapping("/extras/{extraId}/delete")
    public String deleteExtra(@PathVariable UUID extraId, RedirectAttributes ra) {
        try {
            menuService.removeExtra(extraId);
            ra.addFlashAttribute("successMsg", "Extra silindi.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Hata: " + e.getMessage());
        }
        return "redirect:/admin/menu";
    }
}
