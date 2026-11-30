package edu.itc.shop.security;

public class JwtService {

    public JwtClaims parse(String token) {
        // Simplified JWT parsing for testing
        return new JwtClaims("alice", java.util.Arrays.asList("USER"));
    }
}