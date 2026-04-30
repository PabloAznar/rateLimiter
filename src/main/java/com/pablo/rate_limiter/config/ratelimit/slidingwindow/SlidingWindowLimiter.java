package com.pablo.rate_limiter.config.ratelimit.slidingwindow;

import com.pablo.rate_limiter.config.ratelimit.RateAlgorithmStrategy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class SlidingWindowLimiter implements RateAlgorithmStrategy {

    private final RedisTemplate<String, Window> windowRedisTemplate;

    public SlidingWindowLimiter(RedisTemplate<String, Window> windowRedisTemplate) {
        this.windowRedisTemplate = windowRedisTemplate;
    }

    @Override
    public void performRateLimit(String ip, int tokens, int windowSpan) {
        Window window = windowRedisTemplate.opsForValue().get(ip);
        if (window == null) {
            window = new Window();
        }
        window.addTimeStamp(tokens, windowSpan);
        windowRedisTemplate.opsForValue().set(ip, window);
    }
}
