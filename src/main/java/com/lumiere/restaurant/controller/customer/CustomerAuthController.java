package com.lumiere.restaurant.controller.customer;

import com.lumiere.restaurant.domain.entity.CustomerAccount;
import com.lumiere.restaurant.service.CustomerAccountService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;
import java.util.UUID;

/**
 * Handles customer account registration, login, and logout.
 * Uses HttpSession — completely separate from Spring Security (staff auth).
 *
 * Session key: "cust_id" → UUID of the logged-in CustomerAccount.
 */
@Controller
@RequestMapping("/customer/auth")
public class CustomerAuthController {

    static final String SESSION_KEY = "cust_id";

    private final CustomerAccountService customerAccountService;

    public CustomerAuthController(CustomerAccountService customerAccountService) {
        this.customerAccountService = customerAccountService;
    }

    // ── LOGIN ────────────────────────────────────────────────────────────────

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String token,
                            @RequestParam(required = false) String redirect,
                            HttpSession session,
                            Model model) {
        if (token == null || token.isBlank()) {
            return "customer/invalid-session";
        }
        // Do NOT auto-redirect when already logged in — other customers at the same
        // table must be able to switch to their own account on the same device.
        // Instead, pass the currently-signed-in customer so the template can show
        // a "switch account" banner above the form.
        UUID existingId = (UUID) session.getAttribute(SESSION_KEY + "_" + token);
        if (existingId != null) {
            customerAccountService.findById(existingId)
                    .ifPresent(acc -> model.addAttribute("currentCustomer", acc));
        }
        model.addAttribute("sessionToken", token);
        model.addAttribute("redirect", redirect);
        return "customer/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String token,
                        @RequestParam String email,
                        @RequestParam String password,
                        @RequestParam(required = false) String redirect,
                        HttpSession session,
                        RedirectAttributes ra) {
        Optional<CustomerAccount> acc = customerAccountService.login(email, password);
        if (acc.isEmpty()) {
            ra.addFlashAttribute("errorMsg", "Invalid email or password.");
            return "redirect:/customer/auth/login?token=" + token;
        }
        session.setAttribute(SESSION_KEY + "_" + token, acc.get().getId());
        if (redirect != null && !redirect.isBlank()) return "redirect:" + redirect;
        return "redirect:/customer/account?token=" + token;
    }

    // ── REGISTER ─────────────────────────────────────────────────────────────

    @GetMapping("/register")
    public String registerPage(@RequestParam(required = false) String token, Model model) {
        if (token == null || token.isBlank()) {
            return "customer/invalid-session";
        }
        model.addAttribute("sessionToken", token);
        return "customer/register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String token,
                           @RequestParam String name,
                           @RequestParam String email,
                           @RequestParam String password,
                           @RequestParam(required = false) String phone,
                           HttpSession session,
                           RedirectAttributes ra) {
        Optional<CustomerAccount> acc = customerAccountService.register(name, email, password, phone);
        if (acc.isEmpty()) {
            ra.addFlashAttribute("errorMsg", "This email address is already registered.");
            return "redirect:/customer/auth/register?token=" + token;
        }
        session.setAttribute(SESSION_KEY + "_" + token, acc.get().getId());
        ra.addFlashAttribute("successMsg", "Account created! Welcome, " + acc.get().getName() + ".");
        return "redirect:/customer/account?token=" + token;
    }

    // ── LOGOUT ───────────────────────────────────────────────────────────────

    @PostMapping("/logout")
    public String logout(@RequestParam String token, HttpSession session) {
        session.removeAttribute(SESSION_KEY + "_" + token);
        return "redirect:/customer/account?token=" + token;
    }
}
