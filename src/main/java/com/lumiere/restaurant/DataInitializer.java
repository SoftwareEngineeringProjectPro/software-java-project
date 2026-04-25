package com.lumiere.restaurant;

import com.lumiere.restaurant.domain.entity.User;
import com.lumiere.restaurant.domain.enums.UserRole;
import com.lumiere.restaurant.domain.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Seeds a default admin account when the application starts, if none exists.
 */
@Configuration
public class DataInitializer {

    private static final String ADMIN_EMAIL = "admin@lumiere.com";

    @Bean
    CommandLineRunner initDefaultAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByEmail(ADMIN_EMAIL).isPresent()) {
                return;
            }
            User admin = new User(
                    "Admin",
                    ADMIN_EMAIL,
                    passwordEncoder.encode("1234"),
                    UserRole.ADMIN);
            admin.setActive(true);
            userRepository.save(admin);
            System.out.println("Admin user created");
        };
    }
}
