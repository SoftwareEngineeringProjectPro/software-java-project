package com.lumiere.restaurant.service;

import com.lumiere.restaurant.domain.entity.CustomerAccount;
import com.lumiere.restaurant.domain.repository.CustomerAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/**
 * Business logic for customer account registration, login, and loyalty points.
 */
@Service
@Transactional(readOnly = true)
public class CustomerAccountService {

    private final CustomerAccountRepository repo;
    private final PasswordEncoder passwordEncoder;

    public CustomerAccountService(CustomerAccountRepository repo, PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
    }

    /** Registers a new customer. Returns empty if email already taken. */
    @Transactional
    public Optional<CustomerAccount> register(String name, String email, String password, String phone) {
        if (repo.existsByEmail(email)) return Optional.empty();
        CustomerAccount acc = new CustomerAccount(name, email, passwordEncoder.encode(password), phone);
        return Optional.of(repo.save(acc));
    }

    /** Logs in a customer. Returns empty if credentials are wrong. */
    public Optional<CustomerAccount> login(String email, String password) {
        return repo.findByEmail(email)
                .filter(acc -> passwordEncoder.matches(password, acc.getPasswordHash()));
    }

    public Optional<CustomerAccount> findById(UUID id) {
        return repo.findById(id);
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
     * Redeems points for a discount. Deducts 100 points per 10 TL used.
     * Returns the actual discount amount applied.
     */
    @Transactional
    public BigDecimal redeemPoints(UUID customerId, BigDecimal maxDiscount) {
        return repo.findById(customerId).map(acc -> {
            BigDecimal redeemable = acc.getRedeemableAmount().min(maxDiscount);
            int pointsToDeduct = redeemable.intValue() * 10; // 10 TL = 100 points
            acc.redeemPoints(pointsToDeduct);
            repo.save(acc);
            return redeemable;
        }).orElse(BigDecimal.ZERO);
    }
}
