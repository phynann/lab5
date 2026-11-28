package edu.itc.shop.service;

import jakarta.validation.constraints.Positive;

public record PlaceOrder(@Positive long productId, @Positive int quantity) {
}
