package com.lumiere.restaurant.controller.customer;

import com.lumiere.restaurant.domain.entity.CustomerAccount;
import com.lumiere.restaurant.service.CustomerAccountService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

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
    public String loginPage(@RequestParam String token,
                            @RequestParam(required = false) String redirect,
                            HttpSession session,
                            Model model) {
        if (session.getAttribute(SESSION_KEY) != null) {
            return "redirect:/customer/account?token=" + token;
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
            ra.addFlashAttribute("errorMsg", "E-posta veya şifre hatalı.");
            return "redirect:/customer/auth/login?token=" + token;
        }
        session.setAttribute(SESSION_KEY, acc.get().getId());
        if (redirect != null && !redirect.isBlank()) return "redirect:" + redirect;
        return "redirect:/customer/account?token=" + token;
    }

    // ── REGISTER ─────────────────────────────────────────────────────────────

    @GetMapping("/register")
    public String registerPage(@RequestParam String token, Model model) {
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
            ra.addFlashAttribute("errorMsg", "Bu e-posta adresi zaten kayıtlı.");
            return "redirect:/customer/auth/register?token=" + token;
        }
        session.setAttribute(SESSION_KEY, acc.get().getId());
        ra.addFlashAttribute("successMsg", "Hesabınız oluşturuldu! Hoş geldiniz, " + acc.get().getName() + ".");
        return "redirect:/customer/account?token=" + token;
    }

    // ── LOGOUT ───────────────────────────────────────────────────────────────

    @PostMapping("/logout")
    public String logout(@RequestParam String token, HttpSession session) {
        session.removeAttribute(SESSION_KEY);
        return "redirect:/customer/account?token=" + token;
    }
}
