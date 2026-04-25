package com.lumiere.restaurant.scratch;

import com.lumiere.restaurant.service.CustomerAccountService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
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
