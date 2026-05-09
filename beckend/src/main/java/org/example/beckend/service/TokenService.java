package org.example.beckend.service;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenService {
    private final Map<String, String> tokenToLogin = new ConcurrentHashMap<>(); // token -> login
    private final Map<String, Long> tokenExpiration = new ConcurrentHashMap<>();

    public String generateToken(String login) {
        String token = UUID.randomUUID().toString();
        tokenToLogin.put(token, login);
        tokenExpiration.put(token, System.currentTimeMillis() + 24 * 60 * 60 * 1000); // 24h
        return token;
    }

    public String getLoginByToken(String token) {
        if (isTokenValid(token)) {
            return tokenToLogin.get(token);
        }
        return null;
    }

    public boolean isTokenValid(String token) {
        Long exp = tokenExpiration.get(token);
        if (exp == null || System.currentTimeMillis() > exp) {
            invalidateToken(token);
            return false;
        }
        return tokenToLogin.containsKey(token);
    }

    public void invalidateToken(String token) {
        tokenToLogin.remove(token);
        tokenExpiration.remove(token);
    }
}
