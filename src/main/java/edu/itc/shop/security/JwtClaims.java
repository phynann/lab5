package edu.itc.shop.security;

import java.util.List;

/**
 * JWT claims payload.
 */
public record JwtClaims(String subject, List<String> roles) {
}