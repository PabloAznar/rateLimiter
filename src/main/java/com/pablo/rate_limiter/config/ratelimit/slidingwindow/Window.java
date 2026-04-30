package com.pablo.rate_limiter.config.ratelimit.slidingwindow;

import com.pablo.rate_limiter.config.ratelimit.RateLimitException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Window {

    private List<LocalDateTime> timeStamps = new ArrayList<>();

    public void addTimeStamp(int maxRequests, int interval) {
        removeOutdatedTimeStamps(interval);
        if (timeStamps.size() >= maxRequests) {
            throw new RateLimitException("Window rate limit exceeded");
        }
        timeStamps.add(LocalDateTime.now());
    }

    private void removeOutdatedTimeStamps(int interval) {
        LocalDateTime windowStart = LocalDateTime.now().minusMinutes(interval);
        timeStamps.removeIf(ts -> ts.isBefore(windowStart));
    }
}
