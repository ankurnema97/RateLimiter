package com.ankur.RateLimiter.Service;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.util.Collections;

@Service
public class TokenBucketRateLimiter {

    private final StringRedisTemplate stringRedisTemplate;
    private final int capacity;
    private final double refillRate;   // ✅ double not int
    private final String keyPrefix;

    private static final DefaultRedisScript<Long> RATE_LIMIT_SCRIPT;

    static {
        RATE_LIMIT_SCRIPT = new DefaultRedisScript<>();
        RATE_LIMIT_SCRIPT.setLocation(new ClassPathResource("lua/rate_limiter.lua"));
        RATE_LIMIT_SCRIPT.setResultType(Long.class);
    }

    public TokenBucketRateLimiter(
            StringRedisTemplate stringRedisTemplate,
            @Value("${rate.limit.capacity}") int capacity,
            @Value("${rate.limit.refill-rate}") double refillRate,   // ✅ double
            @Value("${rate.limit.key-prefix:rate_limit:}") String keyPrefix) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.capacity = capacity;
        this.refillRate = refillRate;
        this.keyPrefix = keyPrefix;
    }

    public boolean allowRequest(String userId) {
        String key = keyPrefix + userId;   // ✅ namespaced key

        Long result = stringRedisTemplate.execute(
                RATE_LIMIT_SCRIPT,
                Collections.singletonList(key),
                String.valueOf(capacity),
                String.valueOf(refillRate),
                String.valueOf(System.currentTimeMillis())
        );

        return Long.valueOf(1L).equals(result);
    }
}
