package com.example.service_a.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class HttpClientConfigTest {

    @Test
    void shouldStoreHttpTimeoutConfiguration() {

        HttpClientConfig config = new HttpClientConfig(2000);

        assertEquals(2000, config.getConnectTimeoutMs());
    }
}
