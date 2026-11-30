package com.example.service_a.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.service_a.config.RetryConfig;
import com.example.service_a.exception.RetryableServiceBException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

public class RetryServiceTest {

    @Test
    void shouldRetryFailedOperationUntilItSucceeds() {

        RetryConfig config = new RetryConfig(3, 0, 0);

        RetryService retryService = new RetryService(config, ignored -> {}, delay -> delay);

        AtomicInteger attempts = new AtomicInteger();

        String result = retryService.execute(() -> {
            int attempt = attempts.incrementAndGet();

            if (attempt < 3) {
                throw new RetryableServiceBException("Temporary failure");
            }

            return "success";
        });

        assertEquals("success", result);
        assertEquals(3, attempts.get());
    }

    @Test
    void shouldStopAfterMaximumAttempts() {

        RetryConfig config = new RetryConfig(3, 0, 0);
        RetryService retryService = new RetryService(config, ignored -> {}, delay -> delay);

        AtomicInteger attempts = new AtomicInteger();

        assertThrows(
                RuntimeException.class,
                () -> retryService.execute(() -> {
                    attempts.incrementAndGet();
                    throw new RetryableServiceBException("Temporary failure");
                }));

        assertEquals(3, attempts.get());
    }

    @Test
    void shouldNotRetryNonRetryableException() {

        RetryConfig config = new RetryConfig(3, 0, 0);
        RetryService retryService = new RetryService(config, ignored -> {}, delay -> delay);

        AtomicInteger attempts = new AtomicInteger();

        assertThrows(
                RuntimeException.class,
                () -> retryService.execute(() -> {
                    attempts.incrementAndGet();
                    throw new IllegalArgumentException("Bad request");
                }));

        assertEquals(1, attempts.get());
    }

    @Test
    void shouldUseConfiguredDelayBetweenRetries() {

        RetryConfig retryConfig = new RetryConfig(3, 500, 5000);

        List<Long> delays = new ArrayList<>();

        Sleeper sleeper = delays::add;

        RetryService retryService = new RetryService(retryConfig, sleeper, delay -> delay);

        AtomicInteger attempts = new AtomicInteger();

        String result = retryService.execute(() -> {
            if (attempts.incrementAndGet() < 3) {
                throw new RetryableServiceBException("Temporary failure");
            }

            return "success";
        });

        assertEquals("success", result);

        assertEquals(List.of(500L, 1000L), delays);
    }

    @Test
    void shouldCapExponentialBackoffAtMaximumDelay() {

        RetryConfig retryConfig = new RetryConfig(5, 500, 1000);

        List<Long> delays = new ArrayList<>();

        Sleeper sleeper = delays::add;

        RetryService retryService = new RetryService(retryConfig, sleeper, delay -> delay);

        AtomicInteger attempts = new AtomicInteger();

        String result = retryService.execute(() -> {
            if (attempts.incrementAndGet() < 5) {
                throw new RetryableServiceBException("Temporary failure");
            }

            return "success";
        });

        assertEquals("success", result);

        assertEquals(List.of(500L, 1000L, 1000L, 1000L), delays);
    }

    @Test
    void shouldApplyJitterToBackoffDelay() {

        RetryConfig retryConfig = new RetryConfig(3, 500, 5000);

        List<Long> delays = new ArrayList<>();

        Sleeper sleeper = delays::add;

        JitterGenerator jitterGenerator = delay -> delay + 100;

        RetryService retryService = new RetryService(retryConfig, sleeper, jitterGenerator);

        AtomicInteger attempts = new AtomicInteger();

        String result = retryService.execute(() -> {
            if (attempts.incrementAndGet() < 3) {
                throw new RetryableServiceBException("Temporary failure");
            }

            return "success";
        });

        assertEquals("success", result);

        assertEquals(List.of(600L, 1100L), delays);
    }
}
