package com.example.service_a.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class RetryConfigTest {

    @Test
    void shouldStoreRetryConfiguration() {

        RetryConfig retryConfig = new RetryConfig(3, 2000, 10000);

        assertEquals(3, retryConfig.getMaxAttempts());
        assertEquals(2000, retryConfig.getDelayMs());
    }
}
