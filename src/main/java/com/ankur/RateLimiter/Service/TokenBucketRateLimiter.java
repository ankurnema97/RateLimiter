package com.ankur.RateLimiter.Service;

import com.ankur.RateLimiter.Config.RateLimitConfig;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.util.Collections;

@Service
public class TokenBucketRateLimiter {

    private final StringRedisTemplate stringRedisTemplate;
    private final RateLimitConfigService rateLimitConfigService;
    private int capacity;
    private double refillRate;   // ✅ double not int
    private final String keyPrefix;

    private static final DefaultRedisScript<Long> RATE_LIMIT_SCRIPT;

    static {
        RATE_LIMIT_SCRIPT = new DefaultRedisScript<>();
        RATE_LIMIT_SCRIPT.setLocation(new ClassPathResource("lua/rate_limiter.lua"));
        RATE_LIMIT_SCRIPT.setResultType(Long.class);
    }

    public TokenBucketRateLimiter(
            StringRedisTemplate stringRedisTemplate,
            RateLimitConfigService rateLimitConfigService,
            @Value("${rate.limit.key-prefix:rate_limit:}") String keyPrefix) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.rateLimitConfigService = rateLimitConfigService;
        this.keyPrefix = keyPrefix;
    }

    public boolean allowRequest(String userId, RateLimitConfig rateLimitConfig, String endpoint) {
        String key = keyPrefix + userId + ":" + endpoint;
        this.capacity = rateLimitConfig.getCapacity();
        this.refillRate = rateLimitConfig.getRefillRate();

        Long result = stringRedisTemplate.execute(
                RATE_LIMIT_SCRIPT,
                Collections.singletonList(key),
                String.valueOf(this.capacity),
                String.valueOf(this.refillRate),
                String.valueOf(System.currentTimeMillis())
        );

        return Long.valueOf(1L).equals(result);
    }
}
