package com.example.service_a.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.service_a.service.JitterGenerator;
import org.junit.jupiter.api.Test;

class JitterConfigTest {

    @Test
    void shouldReturnOriginalDelayWhenJitterFactorIsZero() {

        JitterConfig jitterConfig = new JitterConfig();

        JitterGenerator jitterGenerator = jitterConfig.jitterGenerator(0.0);

        long delay = 1000;

        long result = jitterGenerator.apply(delay);

        assertEquals(delay, result);
    }
}
