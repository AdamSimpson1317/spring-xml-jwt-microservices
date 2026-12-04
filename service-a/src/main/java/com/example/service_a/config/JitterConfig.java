package com.example.service_a.config;

import com.example.service_a.service.JitterGenerator;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JitterConfig {

    @Bean
    public JitterGenerator jitterGenerator(@Value("${service-b.retry.jitter-factor}") double jitterFactor) {

        return delay -> {
            if (jitterFactor == 0) {
                return delay;
            }

            double min = 1.0 - jitterFactor;
            double max = 1.0 + jitterFactor;

            double multiplier = ThreadLocalRandom.current().nextDouble(min, max);

            return Math.round(delay * multiplier);
        };
    }
}
