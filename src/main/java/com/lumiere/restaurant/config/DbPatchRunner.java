package com.lumiere.restaurant.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;

@Configuration
public class DbPatchRunner {

    @Bean
    ApplicationRunner dropOrderItemsNotNull(DataSource dataSource) {
        return args -> {
            try (Connection conn = dataSource.getConnection();
                 Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE order_items ALTER COLUMN menu_item_id DROP NOT NULL");
            } catch (Exception ignored) {
                // Already nullable or column doesn't exist — safe to ignore
            }
        };
    }
}
