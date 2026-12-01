package com.example.service_b.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ServiceBControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // Test is now obsolete but keeping it to show how to do it
    //    @Test
    //    void shouldReturnServiceBStatus() throws Exception {
    //        mockMvc.perform(get("/api/status"))
    //                .andExpect(status().isOk())
    //                .andExpect(content().string("Service B is running"));
    //    }

    @Test
    void shouldReceiveXMLRequest() throws Exception {
        String xml = """
                <message>
                    <content>Hello Service B</content>
                </message>
                """;

        mockMvc.perform(post("/api/xml")
                        .contentType("application/xml")
                        .header("X-Correlation-ID", "test-correlation-123")
                        .content(xml))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/xml"))
                .andExpect(content().string(containsString("<content>Processed: Hello Service B</content")));
    }

    @Test
    void shouldReturnBadRequestForMalformedXml() throws Exception {

        String invalidXml = """
            <message>
                <content>Hello Service B</content>
            """;

        mockMvc.perform(post("/api/xml")
                        .contentType("application/xml")
                        .header("X-Correlation-ID", "test-correlation-123")
                        .content(invalidXml))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestWhenContentIsMissing() throws Exception {

        String xml = """
            <message>
            <message>
            """;

        mockMvc.perform(post("/api/xml").contentType("application/xml").content(xml))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnMarshalledXmlResponse() throws Exception {

        String xml = """
            <message>
                <content>Hello Service B</content>
            </message>
            """;

        mockMvc.perform(post("/api/xml")
                        .contentType("application/xml")
                        .header("X-Correlation-ID", "test-correlation-123")
                        .content(xml))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/xml"))
                .andExpect(content().string(containsString("<content>Processed: Hello Service B</content>")));
    }

    @Test
    void shouldReturnCorrelationIdInResponse() throws Exception {

        String xml = """
            <message>
                <content>Hello Service B</content>
            </message>
            """;

        String correlationId = "test-correlation-123";

        mockMvc.perform(post("/api/xml")
                        .contentType("application/xml")
                        .header("X-Correlation-ID", correlationId)
                        .content(xml))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Correlation-ID", correlationId));
    }

    @Test
    void shouldReturnBadRequestWhenXmlDoesNotMatchSchema() throws Exception {

        String invalidXml = """
            <message>
                <wrongElement>Hello Service B</wrongElement>
            </message>
            """;

        mockMvc.perform(post("/api/xml")
                        .contentType("application/xml")
                        .header("X-Correlation-Id", "test-correlation-123")
                        .content(invalidXml))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/xml"))
                .andExpect(content()
                        .string(org.hamcrest.Matchers.containsString("<code>XML_SCHEMA_VALIDATION_FAILED</code>")))
                .andExpect(content()
                        .string(org.hamcrest.Matchers.containsString(
                                "<message>XML does not match message schema</message>")))
                .andExpect(content()
                        .string(org.hamcrest.Matchers.containsString(
                                "<correlationId>test-correlation-123</correlationId>")));
    }
}
