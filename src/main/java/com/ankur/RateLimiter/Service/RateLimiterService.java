package com.ankur.RateLimiter.Service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RateLimiterService {

    private final StringRedisTemplate redisTemplate;

    public RateLimiterService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean allowRequest(String userId) {
        String key = "rate:limit" + userId;

        Long count = redisTemplate.opsForValue().increment(key);

        if (count==1) {
            redisTemplate.expire(key, Duration.ofSeconds(10));
        }

        return count<=5;
    }
}
