package com.ankur.RateLimiter.Controller;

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

    public RateLimiterController(TokenBucketRateLimiter rateLimiterService) {
        this.rateLimiterService = rateLimiterService;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<String> checkRateLimit(@PathVariable String userId) {
        boolean allowed = rateLimiterService.allowRequest(userId);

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
