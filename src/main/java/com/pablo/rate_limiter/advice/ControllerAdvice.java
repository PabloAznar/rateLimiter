package com.pablo.rate_limiter.advice;

import com.pablo.rate_limiter.config.RateLimitException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@org.springframework.web.bind.annotation.ControllerAdvice
public class ControllerAdvice {

    @org.springframework.web.bind.annotation.ExceptionHandler(RateLimitException.class)
    public ResponseEntity<String> handleRateLimitExceeedException(RateLimitException rateLimitExceedException) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(rateLimitExceedException.getMessage());
    }

}
