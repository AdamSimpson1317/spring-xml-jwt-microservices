package com.example.service_a.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Getter
@Component
public class RetryConfig {

    private final int maxAttempts;
    private final long delayMs;
    private final long maxDelayMs;

    public RetryConfig(
            @Value("${service-b.retry.max-attempts}") int maxAttempts,
            @Value("${service-b.retry.delay-ms}") long delayMs,
            @Value("${service-b.retry.max-delay-ms}") long maxDelayMs) {

        this.maxAttempts = maxAttempts;
        this.delayMs = delayMs;
        this.maxDelayMs = maxDelayMs;
    }
}
