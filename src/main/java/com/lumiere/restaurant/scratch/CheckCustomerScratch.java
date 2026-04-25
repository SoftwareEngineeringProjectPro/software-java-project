package com.lumiere.restaurant.scratch;

import com.lumiere.restaurant.service.CustomerAccountService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Local/debug only. Not registered when {@code spring.profiles.active} does not include {@code dev}
 * (production uses {@code prod} by default — see application.properties).
 */
@Component
@Profile("dev")
public class CheckCustomerScratch implements CommandLineRunner {
    private final CustomerAccountService service;

    public CheckCustomerScratch(CustomerAccountService service) {
        this.service = service;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("--- SCRATCH CHECK: ert@gmail.com ---");
        service.findByEmailOrPhone("ert@gmail.com").ifPresentOrElse(
            acc -> System.out.println("FOUND: " + acc.getName() + " (Points: " + acc.getPoints() + ")"),
            () -> System.out.println("NOT FOUND: ert@gmail.com")
        );
        System.out.println("-----------------------------------");
    }
}
