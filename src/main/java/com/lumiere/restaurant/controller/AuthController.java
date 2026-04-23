package com.lumiere.restaurant.controller;

import com.lumiere.restaurant.domain.enums.UserRole;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Handles login/logout views and post-login role-based redirect.
 */
@Controller
public class AuthController {

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    /**
     * After successful login, redirects each role to its dedicated dashboard.
     */
    @GetMapping("/dashboard-redirect")
    public String dashboardRedirect(Authentication auth) {
        if (auth == null) return "redirect:/login";

        if (auth.getAuthorities().contains(new SimpleGrantedAuthority(UserRole.ADMIN.getAuthority()))) {
            return "redirect:/admin/dashboard";
        }
        if (auth.getAuthorities().contains(new SimpleGrantedAuthority(UserRole.KITCHEN.getAuthority()))) {
            return "redirect:/staff/kitchen";
        }
        if (auth.getAuthorities().contains(new SimpleGrantedAuthority(UserRole.WAITER.getAuthority()))) {
            return "redirect:/staff/waiter";
        }
        return "redirect:/login";
    }
}
