package com.example.service.impl;

import com.example.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class JwtServiceImpl implements JwtService {

    private static final String TOKEN_PREFIX = "user:token:";

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    private final RedisTemplate<String, Object> redisTemplate;

    public JwtServiceImpl(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public String generateToken(Long userId, String openid) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expiration);

        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

        String token = Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("openid", openid)
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(key)
                .compact();

        String redisKey = TOKEN_PREFIX + userId;
        redisTemplate.opsForValue().set(redisKey, token, expiration, TimeUnit.MILLISECONDS);

        log.info("生成Token: userId={}", userId);
        return token;
    }

    @Override
    public Claims validateToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            log.warn("Token已过期: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.warn("Token验证失败: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public Long getUserIdFromToken(String token) {
        try {
            Claims claims = validateToken(token);
            return Long.parseLong(claims.getSubject());
        } catch (Exception e) {
            log.warn("从Token获取用户ID失败: {}", e.getMessage());
            return null;
        }
    }

    @Override
    public String refreshToken(String token) {
        Claims claims = validateToken(token);
        Long userId = Long.parseLong(claims.getSubject());
        String openid = claims.get("openid", String.class);

        String redisKey = TOKEN_PREFIX + userId;
        redisTemplate.delete(redisKey);

        return generateToken(userId, openid);
    }

    @Override
    public void removeToken(Long userId) {
        String redisKey = TOKEN_PREFIX + userId;
        redisTemplate.delete(redisKey);
        log.info("移除Token: userId={}", userId);
    }
}
