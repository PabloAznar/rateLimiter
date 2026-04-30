package com.pablo.rate_limiter.aspect;

import com.pablo.rate_limiter.config.ratelimit.RateAlgorithmStrategy;
import com.pablo.rate_limiter.config.ratelimit.RateLimiter;
import com.pablo.rate_limiter.factory.RateLimiterFactory;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class RateLimiterAspect {

    private final RateLimiterFactory rateLimiterFactory;
    private final HttpServletRequest request;

    public RateLimiterAspect(RateLimiterFactory rateLimiterFactory, HttpServletRequest request) {
        this.rateLimiterFactory = rateLimiterFactory;
        this.request = request;
    }

    @Around("@annotation(rateLimiter)")
    public Object applyRateLimit(ProceedingJoinPoint joinPoint, RateLimiter rateLimiter) throws Throwable {
        RateAlgorithmStrategy strategy = rateLimiterFactory.getStrategy(rateLimiter.algorithm());
        strategy.performRateLimit(request.getRemoteAddr(), rateLimiter.limit(), rateLimiter.windowSpanMinutes());
        return joinPoint.proceed();
    }
}
