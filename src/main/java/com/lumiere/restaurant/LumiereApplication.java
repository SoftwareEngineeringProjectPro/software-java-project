package com.lumiere.restaurant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Entry point for the Lumière Restaurant QR Order Automation System.
 *
 * <p>Architecture overview:
 * <ul>
 *   <li>UI Layer     — Spring MVC Controllers + Thymeleaf templates</li>
 *   <li>Business Layer — Service classes with @Transactional business logic</li>
 *   <li>Data Layer   — DAO interfaces → DAO implementations → JPA Repositories → Supabase</li>
 * </ul>
 */
@SpringBootApplication
@EnableJpaAuditing
public class LumiereApplication {

    public static void main(String[] args) {
        SpringApplication.run(LumiereApplication.class, args);
    }
}
