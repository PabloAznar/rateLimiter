package com.pablo.rate_limiter.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SlidingWindowLimiter implements RateAlgorithmStrategy {

    @Value("${window.request.limit}")
    private int windowRequestLimit;

    private final ConcurrentHashMap<String, List<LocalDateTime>> ipMap = new ConcurrentHashMap<>();

    @Override
    public void performRateLimit(String ip, int requestLimit, int windowSpan) {
        int limit = requestLimit > 0 ? requestLimit : windowRequestLimit;
        ipMap.compute(ip, (k, timestamps) -> {
            if (timestamps == null) {
                timestamps = new ArrayList<>();
            }
            LocalDateTime windowStart = LocalDateTime.now().minusSeconds(windowSpan);
            timestamps.removeIf(ts -> ts.isBefore(windowStart));
            if (timestamps.size() >= limit) {
                throw new RateLimitException("Window Limit Exceeded");
            }
            timestamps.add(LocalDateTime.now());
            return timestamps;
        });
    }
}
