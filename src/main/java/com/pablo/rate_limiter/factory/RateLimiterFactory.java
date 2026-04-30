package com.pablo.rate_limiter.factory;

import com.pablo.rate_limiter.config.FixedWindowLimiter;
import com.pablo.rate_limiter.config.RateAlgorithmStrategy;
import com.pablo.rate_limiter.config.RateLimiterAlgorithm;
import com.pablo.rate_limiter.config.SlidingWindowLimiter;
import com.pablo.rate_limiter.config.TokenBucketLimiter;
import org.springframework.stereotype.Component;

@Component
public class RateLimiterFactory {

    private final TokenBucketLimiter tokenBucketLimiter;
    private final FixedWindowLimiter fixedWindowLimiter;
    private final SlidingWindowLimiter slidingWindowLimiter;

    public RateLimiterFactory(TokenBucketLimiter tokenBucketLimiter,
                               FixedWindowLimiter fixedWindowLimiter,
                               SlidingWindowLimiter slidingWindowLimiter) {
        this.tokenBucketLimiter = tokenBucketLimiter;
        this.fixedWindowLimiter = fixedWindowLimiter;
        this.slidingWindowLimiter = slidingWindowLimiter;
    }

    public RateAlgorithmStrategy getStrategy(RateLimiterAlgorithm algorithm) {
        return switch (algorithm) {
            case BUCKET -> tokenBucketLimiter;
            case SLIDE_WINDOW -> slidingWindowLimiter;
            case FIXED_WINDOW -> fixedWindowLimiter;
        };
    }
}
