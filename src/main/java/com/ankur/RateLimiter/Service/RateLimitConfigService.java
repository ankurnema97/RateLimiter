package com.ankur.RateLimiter.Service;

import com.ankur.RateLimiter.Config.RateLimitConfig;
import com.ankur.RateLimiter.Config.RedisConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class RateLimitConfigService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    public RateLimitConfig getConfig(String userType, String endpoint) {
        String key = "rate-limit-config:" + userType + ":" + endpoint;

        Map<Object, Object> map = redisTemplate.opsForHash().entries(key);
        RateLimitConfig rateConfig = new RateLimitConfig();

        if (map.get("capacity") != null)
            rateConfig.setCapacity(Integer.parseInt(map.get("capacity").toString()));
        if (map.get("refillRate") != null)
            rateConfig.setRefillRate(Integer.parseInt(map.get("refillRate").toString()));

        return rateConfig;
    }
}
