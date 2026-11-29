package edu.itc.shop.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("shop.security")
public record SecurityProps(
        @NotBlank String jwtSecret,
        @NotBlank String seedAdminPassword,
        @NotBlank String seedCustomerPassword) {
}