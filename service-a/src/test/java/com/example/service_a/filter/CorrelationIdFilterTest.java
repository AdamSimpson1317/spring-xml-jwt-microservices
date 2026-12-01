package com.example.service_a.filter;

import static org.junit.jupiter.api.Assertions.*;

import com.example.service_a.service.CorrelationIdService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

public class CorrelationIdFilterTest {

    @Test
    void shouldSetCorrelationIdDuringRequestAndClearAfterwards() throws Exception {

        CorrelationIdService correlationIdService = new CorrelationIdService();

        CorrelationIdFilter filter = new CorrelationIdFilter(correlationIdService);

        MockHttpServletRequest request = new MockHttpServletRequest();

        MockHttpServletResponse response = new MockHttpServletResponse();

        AtomicReference<String> correlationIdDuringRequest = new AtomicReference<>();

        FilterChain chain = (ignoredRequest, ignoredResponse) ->
                correlationIdDuringRequest.set(correlationIdService.getCurrentCorrelationId());

        filter.doFilter(request, response, chain);

        assertNotNull(correlationIdDuringRequest.get());

        assertNull(correlationIdService.getCurrentCorrelationId());
    }

    @Test
    void shouldClearCorrelationIdWhenRequestFails() {

        CorrelationIdService correlationIdService = new CorrelationIdService();

        CorrelationIdFilter filter = new CorrelationIdFilter(correlationIdService);

        MockHttpServletRequest request = new MockHttpServletRequest();

        MockHttpServletResponse response = new MockHttpServletResponse();

        AtomicReference<String> correlationIdDuringRequest = new AtomicReference<>();

        FilterChain chain = (ignoredRequest, ignoredResponse) -> {
            correlationIdDuringRequest.set(correlationIdService.getCurrentCorrelationId());

            throw new ServletException("Simulated request failure");
        };

        assertThrows(ServletException.class, () -> filter.doFilter(request, response, chain));

        assertNotNull(correlationIdDuringRequest.get());

        assertNull(correlationIdService.getCurrentCorrelationId());
    }
}
