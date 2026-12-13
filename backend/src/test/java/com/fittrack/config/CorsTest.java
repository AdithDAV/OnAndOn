package com.fittrack.config;

import com.fittrack.ApiTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@TestPropertySource(properties = "fittrack.allowed-origins=https://adithdav.github.io, http://localhost:5173")
class CorsTest extends ApiTestSupport {

    @Test
    void thePagesSiteMayCallTheApiWithItsToken() throws Exception {
        mvc.perform(options("/api/summary/2026-12-12")
                        .header("Origin", "https://adithdav.github.io")
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "X-App-Token"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://adithdav.github.io"));
    }

    @Test
    void otherSitesAreRefused() throws Exception {
        mvc.perform(get("/api/profile").header("Origin", "https://example.com"))
                .andExpect(status().isForbidden());
    }
}
