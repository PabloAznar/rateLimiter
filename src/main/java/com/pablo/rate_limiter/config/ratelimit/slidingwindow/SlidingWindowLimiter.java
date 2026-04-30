package com.pablo.rate_limiter.config.ratelimit.slidingwindow;

import com.pablo.rate_limiter.config.ratelimit.RateAlgorithmStrategy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class SlidingWindowLimiter implements RateAlgorithmStrategy {

    private final RedisTemplate<String, Object> redisTemplate;

    public SlidingWindowLimiter(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void performRateLimit(String ip, int tokens, int windowSpan) {
        Window window = (Window) redisTemplate.opsForValue().get(ip);
        if (window == null) {
            window = new Window();
        }
        window.addTimeStamp(tokens, windowSpan);
        redisTemplate.opsForValue().set(ip, window);
    }
}
