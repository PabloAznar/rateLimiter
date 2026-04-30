package com.pablo.rate_limiter.config.ratelimit.tokenbucket;

import com.pablo.rate_limiter.config.ratelimit.RateAlgorithmStrategy;
import com.pablo.rate_limiter.config.ratelimit.RateLimitException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class TokenBucketLimiter implements RateAlgorithmStrategy {

    @Value("${bucket.token.max.size}")
    private int maxSize;

    @Value("${bucket.token.spawn.rate}")
    private int spawnRate;

    private final RedisTemplate<String, Object> redisTemplate;

    public TokenBucketLimiter(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @PostConstruct
    private void startRefillScheduler() {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::increaseTokens, spawnRate, spawnRate, TimeUnit.MINUTES);
    }

    @Override
    public void performRateLimit(String ip, int tokens, int windowSpan) {
        Integer currentTokens = (Integer) redisTemplate.opsForValue().get(ip);
        if (Objects.isNull(currentTokens)) {
            currentTokens = tokens;
        }
        if (currentTokens <= 0) {
            throw new RateLimitException("Tokens limit reached");
        }
        redisTemplate.opsForValue().set(ip, currentTokens - 1);
    }

    private void increaseTokens() {
        Set<String> keys = redisTemplate.keys("*");
        if (keys == null || keys.isEmpty()) {
            return;
        }
        keys.forEach(key -> {
            Integer tokenValue = (Integer) redisTemplate.opsForValue().get(key);
            if (tokenValue != null && tokenValue < maxSize) {
                redisTemplate.opsForValue().set(key, tokenValue + 1);
            }
        });
    }
}
