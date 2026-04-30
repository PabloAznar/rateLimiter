package com.pablo.rate_limiter.config;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class FixedWindowLimiter implements RateAlgorithmStrategy {

    private final ConcurrentHashMap<String, LimitHolder> ipMap = new ConcurrentHashMap<>();

    @Override
    public void performRateLimit(String ip, int requestLimit, int windowSpan) {
        LimitHolder holder = ipMap.compute(ip, (k, existing) -> {
            if (existing == null || existing.isExpired()) {
                return new LimitHolder(windowSpan, requestLimit);
            }
            return existing;
        });
        holder.decreaseRequestLimit();
    }

    private static class LimitHolder {
        private final LocalDateTime endTime;
        private final AtomicInteger remaining;

        LimitHolder(int windowSpanMinutes, int limit) {
            this.endTime = LocalDateTime.now().plusMinutes(windowSpanMinutes);
            this.remaining = new AtomicInteger(limit);
        }

        boolean isExpired() {
            return endTime.isBefore(LocalDateTime.now());
        }

        void decreaseRequestLimit() {
            if (remaining.decrementAndGet() < 0) {
                remaining.incrementAndGet();
                throw new RateLimitException("Window limit reached until " + endTime);
            }
        }
    }
}
