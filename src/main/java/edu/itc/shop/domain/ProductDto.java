package edu.itc.shop.domain;

import java.math.BigDecimal;

/**
 * DTO for product transfer requests (customer-facing).
 */
public record ProductDto(long id, String sku, String name, long price, int stock) {
}