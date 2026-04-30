package com.pablo.rate_limiter.config.ratelimit.slidingwindow;

import com.pablo.rate_limiter.config.ratelimit.RateLimitException;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ext.javatime.deser.LocalDateTimeDeserializer;
import tools.jackson.databind.ext.javatime.ser.LocalDateTimeSerializer;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Window implements Serializable {

    @JsonSerialize(contentUsing = LocalDateTimeSerializer.class)
    @JsonDeserialize(contentUsing = LocalDateTimeDeserializer.class)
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
