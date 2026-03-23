package com.ankur.RateLimiter.Controller;

import com.ankur.RateLimiter.Config.RateLimitConfig;
import com.ankur.RateLimiter.Service.RateLimitConfigService;
import com.ankur.RateLimiter.Service.TokenBucketRateLimiter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rate-limit")
public class RateLimiterController {

    private final TokenBucketRateLimiter rateLimiterService;
    private RateLimitConfigService rateLimitConfigService;
    private RateLimitConfig rateLimitConfig;

    public RateLimiterController(TokenBucketRateLimiter rateLimiterService, RateLimitConfigService rateLimitConfigService) {
        this.rateLimiterService = rateLimiterService;
        this.rateLimitConfigService = rateLimitConfigService;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<String> checkRateLimit(@PathVariable String userId) {
        this.rateLimitConfig = rateLimitConfigService.getConfig("free");
        boolean allowed = rateLimiterService.allowRequest(userId, rateLimitConfig);

        if (allowed) {
            return ResponseEntity.ok("Request allowed");
        } else {
            // ✅ 429 is the correct HTTP status for rate limiting
            return ResponseEntity
                    .status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Rate limit exceeded. Try again later.");
        }
    }
}
