package com.universal.ecosystem.authservice.service.jwt;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private final RedisTemplate<String, String> redisTemplate;
    private static final String PREFIX = "blacklist_access_token:";

    public void blacklist(String token, Duration ttl) {
        redisTemplate.opsForValue().set(PREFIX + token, "revoked", ttl);
    }

    public boolean isBlacklisted(String token) {
        Boolean exists = redisTemplate.hasKey(PREFIX + token);
        return Boolean.TRUE.equals(exists);
    }
}
