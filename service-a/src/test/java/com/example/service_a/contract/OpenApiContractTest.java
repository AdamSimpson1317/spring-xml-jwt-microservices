package com.example.service_a.contract;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
public class OpenApiContractTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldDocumentMessageEndpoint() throws Exception {

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/message'].post").exists());
    }

    @Test
    void shouldDocumentMessageResponseCodes() throws Exception {

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/message'].post.responses['200']")
                        .exists())
                .andExpect(jsonPath("$.paths['/api/message'].post.responses['400']")
                        .exists())
                .andExpect(jsonPath("$.paths['/api/message'].post.responses['502']")
                        .exists())
                .andExpect(jsonPath("$.paths['/api/message'].post.responses['503']")
                        .exists());
    }
}
