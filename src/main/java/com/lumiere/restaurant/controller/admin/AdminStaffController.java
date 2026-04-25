package com.lumiere.restaurant.controller.admin;

import com.lumiere.restaurant.domain.entity.User;
import com.lumiere.restaurant.domain.enums.UserRole;
import com.lumiere.restaurant.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

/**
 * Admin staff management — create, edit, deactivate, delete staff accounts.
 */
@Controller
@RequestMapping("/admin/staff")
public class AdminStaffController {

    private final UserService userService;

    public AdminStaffController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String staff(Model model) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("roles", UserRole.values());
        model.addAttribute("activePage", "staff");
        return "admin/staff";
    }

    @PostMapping
    public String createStaff(@RequestParam String name,
                              @RequestParam String email,
                              @RequestParam String password,
                              @RequestParam UserRole role,
                              RedirectAttributes ra) {
        try {
            User u = userService.createUser(name, email, password, role);
            ra.addFlashAttribute("successMsg", u.getName() + " eklendi.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Hata: " + e.getMessage());
        }
        return "redirect:/admin/staff";
    }

    @PostMapping("/{id}/edit")
    public String editStaff(@PathVariable UUID id,
                            @RequestParam String name,
                            @RequestParam String email,
                            @RequestParam UserRole role,
                            @RequestParam(required = false) String newPassword,
                            RedirectAttributes ra) {
        try {
            User u = userService.updateUser(id, name, email, role, newPassword);
            ra.addFlashAttribute("successMsg", u.getName() + " güncellendi.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Güncelleme hatası: " + e.getMessage());
        }
        return "redirect:/admin/staff";
    }

    @PostMapping("/{id}/toggle")
    public String toggleActive(@PathVariable UUID id, RedirectAttributes ra) {
        try {
            User u = userService.toggleActive(id);
            ra.addFlashAttribute("successMsg", u.getName() + (u.isActive() ? " aktifleştirildi." : " devre dışı bırakıldı."));
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Hata: " + e.getMessage());
        }
        return "redirect:/admin/staff";
    }

    @PostMapping("/{id}/delete")
    public String deleteStaff(@PathVariable UUID id, RedirectAttributes ra) {
        try {
            userService.findById(id).ifPresent(u -> {
                userService.delete(id);
                ra.addFlashAttribute("successMsg", u.getName() + " silindi.");
            });
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Silme hatası: " + e.getMessage());
        }
        return "redirect:/admin/staff";
    }
}
