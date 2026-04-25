package com.lumiere.restaurant.domain.repository;

import com.lumiere.restaurant.domain.entity.CustomerAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerAccountRepository extends JpaRepository<CustomerAccount, UUID> {
    Optional<CustomerAccount> findByEmailIgnoreCase(String email);
    Optional<CustomerAccount> findByPhone(String phone);
    boolean existsByEmailIgnoreCase(String email);
}
