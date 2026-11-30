package edu.itc.shop.security;

/**
 * Exception thrown when JWT parsing fails.
 */
public class JwtException extends RuntimeException {
    public JwtException(String message) {
        super(message);
    }
}