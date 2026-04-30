package com.pablo.rate_limiter.config.ratelimit.fixedwindow;

import com.pablo.rate_limiter.config.ratelimit.RateAlgorithmStrategy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Objects;

@Component
public class FixedWindowLimiter implements RateAlgorithmStrategy {

    private final RedisTemplate<String, Object> redisTemplate;

    public FixedWindowLimiter(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void performRateLimit(String ip, int tokens, int windowSpan) {
        LimitHolder limitHolder = (LimitHolder) redisTemplate.opsForValue().get(ip);
        if (Objects.isNull(limitHolder) || limitHolder.isExpired()) {
            limitHolder = new LimitHolder(LocalDateTime.now().plusMinutes(windowSpan), tokens);
        }
        limitHolder.decreaseCounter();
        redisTemplate.opsForValue().set(ip, limitHolder);
    }
}
