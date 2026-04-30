package com.pablo.rate_limiter.service;

import com.pablo.rate_limiter.config.RateAlgorithmStrategy;
import com.pablo.rate_limiter.config.RateLimiter;
import com.pablo.rate_limiter.factory.RateLimiterFactory;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Aspect
@Component
public class RateLimiterService {

    private final RateLimiterFactory rateLimiterFactory;

    private final HttpServletRequest httpServletRequest;

    public RateLimiterService(final RateLimiterFactory rateLimiterFactory, HttpServletRequest httpServletRequest) {
        this.rateLimiterFactory = rateLimiterFactory;
        this.httpServletRequest = httpServletRequest;
    }

    @Around("@annotation(com.pablo.rate_limiter.config.RateLimiter)")
    public Object performRateLimiter(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature methodSignature = (MethodSignature)joinPoint.getSignature();
        Method method = methodSignature.getMethod();
        RateLimiter rateLimiter = method.getAnnotation(RateLimiter.class);
        RateAlgorithmStrategy rateLimiterStrategy = rateLimiterFactory.getStrategy(rateLimiter.algorithm());
        rateLimiterStrategy.performRateLimit(httpServletRequest.getRemoteAddr(), rateLimiter.limit(),  rateLimiter.windowSpanMinutes());
        return joinPoint.proceed();
    }

}
