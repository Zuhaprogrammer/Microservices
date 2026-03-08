package com.universal.ecosystem.authservice.service.jwt;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RedisTemplate<String, String> redisTemplate;

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    private static final String PREFIX = "refresh_token:";

    public void save(String token, String username) {

        redisTemplate.opsForValue().set(
                PREFIX + token,
                username,
                Duration.ofMillis(refreshTokenExpiration));
    }

    public String getUsername(String token) {
        return redisTemplate.opsForValue().get(PREFIX + token);
    }

    public boolean isValid(String token) {
        Boolean exists = redisTemplate.hasKey(PREFIX + token);
        return Boolean.TRUE.equals(exists);
    }

    public void delete(String token) {
        redisTemplate.delete(PREFIX + token);
    }

    public void rotate(String oldToken, String newToken, String username) {
        delete(oldToken);
        save(newToken, username);
    }
}
