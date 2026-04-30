package com.pablo.rate_limiter.factory;

import com.pablo.rate_limiter.config.ratelimit.fixedwindow.FixedWindowLimiter;
import com.pablo.rate_limiter.config.ratelimit.RateAlgorithmStrategy;
import com.pablo.rate_limiter.config.ratelimit.RateLimiterAlgorithm;
import com.pablo.rate_limiter.config.ratelimit.slidingwindow.SlidingWindowLimiter;
import com.pablo.rate_limiter.config.ratelimit.tokenbucket.TokenBucketLimiter;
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
