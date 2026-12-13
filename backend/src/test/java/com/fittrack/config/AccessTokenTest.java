package com.fittrack.config;

import com.fittrack.ApiTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@TestPropertySource(properties = "fittrack.access-token=secret-123")
class AccessTokenTest extends ApiTestSupport {

    @Test
    void rejectsRequestsWithoutTheToken() throws Exception {
        mvc.perform(get("/api/profile")).andExpect(status().isUnauthorized());
    }

    @Test
    void acceptsRequestsWithTheToken() throws Exception {
        mvc.perform(get("/api/profile").header("X-App-Token", "secret-123")).andExpect(status().isOk());
    }

    @Test
    void healthCheckStaysOpenForTheHost() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }
}
