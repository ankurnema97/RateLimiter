package com.ankur.RateLimiter.Config;

import lombok.Setter;

public class RateLimitConfig {

    @Setter
    private int capacity;
    private double refillRate;

    public void setRefillRate(int refillRate) {
        this.refillRate = refillRate;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getRefillRate() {
        return refillRate;
    }
}
