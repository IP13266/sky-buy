package com.example.service;

import io.jsonwebtoken.Claims;

public interface JwtService {
    String generateToken(Long userId, String openid);

    Claims validateToken(String token);

    Long getUserIdFromToken(String token);

    String refreshToken(String token);

    void removeToken(Long userId);
}
