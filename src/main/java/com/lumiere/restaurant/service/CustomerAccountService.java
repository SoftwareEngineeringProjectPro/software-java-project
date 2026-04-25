package com.lumiere.restaurant.service;

import com.lumiere.restaurant.domain.entity.CustomerAccount;
import com.lumiere.restaurant.domain.repository.CustomerAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Business logic for customer account registration, login, and loyalty points.
 */
@Service
@Transactional(readOnly = true)
public class CustomerAccountService {

    private static final Logger log = LoggerFactory.getLogger(CustomerAccountService.class);

    private final CustomerAccountRepository repo;
    private final PasswordEncoder passwordEncoder;

    public CustomerAccountService(CustomerAccountRepository repo, PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
    }

    /** Registers a new customer. Returns empty if email already taken. */
    @Transactional
    public Optional<CustomerAccount> register(String name, String email, String password, String phone) {
        if (repo.existsByEmailIgnoreCase(email)) return Optional.empty();
        CustomerAccount acc = new CustomerAccount(name, email, passwordEncoder.encode(password), phone);
        return Optional.of(repo.save(acc));
    }

    /** Logs in a customer. Returns empty if credentials are wrong. */
    public Optional<CustomerAccount> login(String email, String password) {
        return repo.findByEmailIgnoreCase(email)
                .filter(acc -> passwordEncoder.matches(password, acc.getPasswordHash()));
    }

    public Optional<CustomerAccount> findById(UUID id) {
        return repo.findById(id);
    }

    /** Finds a customer by exactly matching email or phone. */
    public Optional<CustomerAccount> findByEmailOrPhone(String query) {
        if (query == null || query.isBlank()) return Optional.empty();
        String trimmed = query.trim();
        log.info("Looking up customer with query: {}", trimmed);
        
        // Try exact email (case-insensitive)
        Optional<CustomerAccount> byEmail = repo.findByEmailIgnoreCase(trimmed);
        if (byEmail.isPresent()) return byEmail;

        // Try phone lookup. If query is digits only, try matching against stored phone
        // but also try variants (with/without leading zero).
        Optional<CustomerAccount> byPhone = repo.findByPhone(trimmed);
        if (byPhone.isPresent()) return byPhone;
        
        // If query is just digits and doesn't match exactly, try adding or removing a leading '0'
        if (trimmed.matches("\\d+")) {
            if (trimmed.startsWith("0")) {
                byPhone = repo.findByPhone(trimmed.substring(1));
            } else {
                byPhone = repo.findByPhone("0" + trimmed);
            }
            if (byPhone.isPresent()) return byPhone;
        }

        log.warn("Customer not found for query: {}", trimmed);
        return Optional.empty();
    }

    /** Awards points for an order and saves. */
    @Transactional
    public void awardPoints(UUID customerId, BigDecimal orderTotal) {
        repo.findById(customerId).ifPresent(acc -> {
            acc.awardPoints(orderTotal);
            repo.save(acc);
        });
    }

    /**
     * Redeems points for a discount. Deducts 10 points per 1 TL used.
     * Returns the actual discount amount applied.
     */
    @Transactional
    public BigDecimal redeemPoints(UUID customerId, BigDecimal maxDiscount) {
        return repo.findById(customerId).map(acc -> {
            BigDecimal redeemable = acc.getRedeemableAmount().min(maxDiscount);
            // 1 TL = 10 points
            int pointsToDeduct = redeemable.multiply(new BigDecimal("10")).intValue();
            acc.redeemPoints(pointsToDeduct);
            repo.save(acc);
            return redeemable;
        }).orElse(BigDecimal.ZERO);
    }
}
