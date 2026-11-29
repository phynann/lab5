package edu.itc.shop.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

/**
 * Product entity.
 */
@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    /**
     * Price in cents (computed from BigDecimal price).
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private Integer priceCents;

    @Positive
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /**
     * SKU (unique constraint at database level).
     */
    @Column(nullable = false, unique = true)
    private String sku;

    @PositiveOrZero
    @Column(nullable = false)
    private int stock;

    protected Product() {
    }

    public Product(String name, BigDecimal price, int stock) {
        this.name = name;
        this.priceCents = convertToPriceCents(price);
        this.price = price;
        this.stock = stock;
        this.sku = generateSku();
    }

    private Integer convertToPriceCents(BigDecimal price) {
        return Math.round(price.multiply(new java.math.BigDecimal(100)).intValue());
    }

    private String generateSku() {
        return "SKU-" + System.currentTimeMillis();
    }

    /**
     * Pre-persist handler to ensure derived fields are set before saving.
     */
    @PrePersist
    private void prePersist() {
        // Ensure priceCents is always available if not already set
        if (priceCents == null) {
            this.priceCents = convertToPriceCents(price);
        }
        // Ensure sku is always available if not already set  
        if (sku == null || sku.isEmpty()) {
            this.sku = generateSku();
        }
    }

    public Long getId() {
        return id;
    }
}

