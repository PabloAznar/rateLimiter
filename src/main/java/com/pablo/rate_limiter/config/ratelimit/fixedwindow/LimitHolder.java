package com.pablo.rate_limiter.config.ratelimit.fixedwindow;

import com.pablo.rate_limiter.config.ratelimit.RateLimitException;

import java.io.Serializable;
import java.time.LocalDateTime;

public class LimitHolder implements Serializable {

    private final LocalDateTime endDate;
    private int counter;

    public LimitHolder(LocalDateTime endDate, int limit) {
        this.endDate = endDate;
        this.counter = limit;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public int getCounter() {
        return counter;
    }

    public void decreaseCounter() {
        if (counter <= 0) {
            throw new RateLimitException("Window limit exceeded until " + endDate);
        }
        counter--;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(endDate);
    }
}
