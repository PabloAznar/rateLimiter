package com.pablo.rate_limiter.config.ratelimit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimiter {

    int limit() default 0;
    int windowSpanMinutes() default 0;
    RateLimiterAlgorithm algorithm() default RateLimiterAlgorithm.BUCKET;
}
