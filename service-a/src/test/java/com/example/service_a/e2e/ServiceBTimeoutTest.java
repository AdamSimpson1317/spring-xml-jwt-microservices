package com.example.service_a.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
            "service-b.retry.max-attempts=3",
            "service-b.retry.delay-ms=1",
            "service-b.retry.max-delay-ms=1",
            "service-b.retry.jitter-factor=0.01",
            "service-b.http.request-timeout-ms=100",
            "resilience4j.circuitbreaker.instances.serviceB.minimum-number-of-calls=100"
        })
class ServiceBTimeoutTest {

    private static final AtomicInteger requestCount = new AtomicInteger();

    private static HttpServer fakeServiceB;

    @Value("${local.server.port}")
    private int serviceAPort;

    @DynamicPropertySource
    static void configureFakeServiceB(DynamicPropertyRegistry registry) throws IOException {

        fakeServiceB = HttpServer.create(new InetSocketAddress("localhost", 0), 0);

        fakeServiceB.createContext("/api/xml", exchange -> {
            requestCount.incrementAndGet();

            try {
                Thread.sleep(500);

                byte[] body = """
            <message>
                <content>Processed: Hello Service B</content>
            </message>
            """.getBytes();

                exchange.sendResponseHeaders(200, body.length);
                exchange.getResponseBody().write(body);

            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            } finally {
                exchange.close();
            }
        });

        fakeServiceB.setExecutor(Executors.newCachedThreadPool());

        fakeServiceB.start();

        int fakeServiceBPort = fakeServiceB.getAddress().getPort();

        registry.add("service-b.url", () -> "http://localhost:" + fakeServiceBPort);
    }

    @BeforeEach
    void resetRequestCount() {
        requestCount.set(0);
    }

    @AfterAll
    static void stopFakeServiceB() {
        if (fakeServiceB != null) {
            fakeServiceB.stop(0);
        }
    }

    @Test
    void shouldReturnServiceUnavailableWhenServiceBTimesOut() throws Exception {

        String xml = """
            <message>
                <content>Hello Service B</content>
            </message>
            """;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + serviceAPort + "/api/message"))
                .header("Content-Type", "application/xml")
                .POST(HttpRequest.BodyPublishers.ofString(xml))
                .build();

        HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(503, response.statusCode());

        assertEquals(3, requestCount.get());
    }
}
