package com.example.service_a.service;

import com.example.service_a.config.RetryConfig;
import com.example.service_a.exception.RetryExhaustedException;
import com.example.service_a.exception.RetryableServiceBException;
import com.example.service_a.exception.ServiceBClientException;
import java.util.concurrent.Callable;
import org.springframework.stereotype.Service;

@Service
public class RetryService {

    private final RetryConfig retryConfig;
    private final Sleeper sleeper;
    private final JitterGenerator jitterGenerator;

    public RetryService(RetryConfig retryConfig, Sleeper sleeper, JitterGenerator jitterGenerator) {
        this.retryConfig = retryConfig;
        this.sleeper = sleeper;
        this.jitterGenerator = jitterGenerator;
    }

    public <T> T execute(Callable<T> operation) {

        int attempts = 0;

        while (attempts < retryConfig.getMaxAttempts()) {

            try {
                attempts++;

                return operation.call();

            } catch (RetryableServiceBException exception) {

                if (attempts >= retryConfig.getMaxAttempts()) {
                    throw new RetryExhaustedException("Operation failed after maximum retry attempts", exception);
                }

                waitBeforeRetry(attempts);

            } catch (ServiceBClientException exception) {

                throw exception;

            } catch (Exception exception) {

                throw new RuntimeException("Operation failed", exception);
            }
        }

        throw new IllegalStateException("Retry loop completed unexpectedly");
    }

    private void waitBeforeRetry(int attempts) {

        long backoffDelay = Math.min(retryConfig.getMaxDelayMs(), retryConfig.getDelayMs() * (1L << (attempts - 1)));

        long delay = Math.min(retryConfig.getMaxDelayMs(), jitterGenerator.apply(backoffDelay));

        try {
            sleeper.sleep(delay);

        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();

            throw new RuntimeException("Retry interrupted", exception);
        }
    }
}
