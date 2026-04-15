package com.ankur.RateLimiter.Filter;

import com.ankur.RateLimiter.Config.RateLimitConfig;
import com.ankur.RateLimiter.Service.RateLimitConfigService;
import com.ankur.RateLimiter.Service.TokenBucketRateLimiter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class RateLimiterFilter extends OncePerRequestFilter {

    private final TokenBucketRateLimiter tokenBucketRateLimiter;
    private RateLimitConfig rateLimitConfig;

    @Autowired
    private RateLimitConfigService rateLimitConfigService;

    public RateLimiterFilter(TokenBucketRateLimiter tokenBucketRateLimiter) {
        this.tokenBucketRateLimiter = tokenBucketRateLimiter;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String userId = request.getHeader("X-USER-ID");
        String userType = request.getHeader("X-USER-TYPE");
        String endpoint = request.getRequestURI();

        if (userId == null) {
            userId = request.getRemoteAddr();
        }

        rateLimitConfig = rateLimitConfigService.getConfig(userType, endpoint);

        boolean allowed = tokenBucketRateLimiter.allowRequest(userId, rateLimitConfig, endpoint);

        if(!allowed) {
            response.setStatus(429);
            response.getWriter().write("Rate limit exceeded");
            System.out.println("Rate limit exceeded for user: " + userId);
            return;
        }

        filterChain.doFilter(request, response);
    }
}

