package com.example.service_a.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
public class ServiceAControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @Test
    void shouldAcceptMessageRequest() throws Exception {

        String xml = """
                <message>
                    <content>Hello Service B</content>
                </message>
                """;

        mockMvc.perform(post("/api/message").contentType("application/xml").content(xml))
                .andExpect(content().contentTypeCompatibleWith("application/xml"))
                .andExpect(content()
                        .string(org.hamcrest.Matchers.containsString("<content>Processed: Hello Service B</content>")));
    }

    @Test
    void shouldReturnServiceUnavailableWhenCircuitBreakerIsOpen() throws Exception {

        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("serviceB");

        circuitBreaker.transitionToOpenState();

        String xml = """
            <message>
                <content>Hello Service B</content>
            </message>
            """;

        try {
            mockMvc.perform(post("/api/message").contentType("application/xml").content(xml))
                    .andExpect(status().isServiceUnavailable())
                    .andExpect(content().contentTypeCompatibleWith("application/xml"))
                    .andExpect(
                            content().string(org.hamcrest.Matchers.containsString("<code>CIRCUIT_BREAKER_OPEN</code>")))
                    .andExpect(content()
                            .string(org.hamcrest.Matchers.containsString(
                                    "<message>Service B is temporarily unavailable</message>")));
        } finally {
            circuitBreaker.reset();
        }
    }

    @Test
    void shouldReturnBadRequestWhenXmlDoesNotMatchSchema() throws Exception {

        String invalidXml = """
            <message>
                <wrongElement>Hello Service B</wrongElement>
            </message>
            """;

        mockMvc.perform(post("/api/message").contentType("application/xml").content(invalidXml))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/xml"))
                .andExpect(content()
                        .string(org.hamcrest.Matchers.containsString("<code>XML_SCHEMA_VALIDATION_FAILED</code>")))
                .andExpect(content()
                        .string(org.hamcrest.Matchers.containsString(
                                "<message>XML does not match message schema</message>")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("<correlationId>")));
    }

    @Test
    void shouldReturnStructuredErrorWhenXmlIsMalformed() throws Exception {

        String malformedXml = """
            <message>
                <content>Hello Service B</content>
            </message
            """;

        mockMvc.perform(post("/api/message").contentType("application/xml").content(malformedXml))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/xml"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("<code>MALFORMED_XML</code>")));
    }
}
