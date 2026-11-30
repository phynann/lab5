package edu.itc.shop.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("shop.seed")
public record SeedProps(
        String adminPassword,
        String customerPassword) {

    public SeedProps {
        if (adminPassword == null || adminPassword.isBlank()) {
            adminPassword = "Admin-pass-123";
        }
        if (customerPassword == null || customerPassword.isBlank()) {
            customerPassword = "Alice-pass-123";
        }
    }
}
