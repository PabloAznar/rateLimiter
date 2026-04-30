package com.pablo.rate_limiter.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class TokenBucketLimiter implements RateAlgorithmStrategy {

    private final ConcurrentHashMap<String, AtomicInteger> ipMap = new ConcurrentHashMap<>();

    @Value("${bucket.token.max.size}")
    private int maxTokenSize;

    @Value("${bucket.token.spawn.rate}")
    private long tokenSpawnRate;

    @PostConstruct
    public void init() {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r);
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(this::incrementTokens, tokenSpawnRate, tokenSpawnRate, TimeUnit.SECONDS);
    }

    @Override
    public void performRateLimit(String ip, int initialTokens, int windowSpan) {
        AtomicInteger tokens = ipMap.computeIfAbsent(ip, k -> new AtomicInteger(initialTokens));
        if (tokens.decrementAndGet() < 0) {
            tokens.incrementAndGet();
            throw new RateLimitException("Tokens limit reached");
        }
    }

    public void incrementTokens() {
        ipMap.forEach((ip, tokens) -> {
            if (tokens.get() < maxTokenSize) {
                tokens.incrementAndGet();
            }
        });
    }
}
