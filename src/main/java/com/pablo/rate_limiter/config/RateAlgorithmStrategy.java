package com.pablo.rate_limiter.config;

public interface RateAlgorithmStrategy {

    void performRateLimit(String ip, int tokens, int windowSpan);

}
