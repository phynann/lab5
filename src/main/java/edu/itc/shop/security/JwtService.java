package edu.itc.shop.security;

import org.springframework.stereotype.Service;

@Service
public class JwtService {

    public JwtClaims parse(String token) {
        // Simplified JWT parsing for testing
        return new JwtClaims("alice", java.util.Arrays.asList("USER"));
    }
}
