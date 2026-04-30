package com.pablo.rate_limiter.controller;

import com.pablo.rate_limiter.config.ratelimit.RateLimiter;
import com.pablo.rate_limiter.config.ratelimit.RateLimiterAlgorithm;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class HealthCheckController {

    @RateLimiter(limit = 5, windowSpanMinutes = 1, algorithm = RateLimiterAlgorithm.FIXED_WINDOW)
    @GetMapping("/health")
    public String healthCheck() {
        return "Ok";
    }
}
