package com.ankur.RateLimiter.Filter;

import com.ankur.RateLimiter.Service.TokenBucketRateLimiter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class RateLimiterFilter extends OncePerRequestFilter {

    private final TokenBucketRateLimiter tokenBucketRateLimiter;

    public RateLimiterFilter(TokenBucketRateLimiter tokenBucketRateLimiter) {
        this.tokenBucketRateLimiter = tokenBucketRateLimiter;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String userId = request.getHeader("X-USER-ID");

        if (userId == null) {
            userId = request.getRemoteAddr();
        }

        boolean allowed = tokenBucketRateLimiter.allowRequest(userId);

        if(!allowed) {
            response.setStatus(429);
            response.getWriter().write("Rate limit exceeded");
            System.out.println("Rate limit exceeded for user: " + userId);
            return;
        }

        filterChain.doFilter(request, response);
    }
}

