package com.onandon;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:token;DB_CLOSE_DELAY=-1",
        "onandon.access-token=s3cret"})
@AutoConfigureMockMvc
class AccessTokenTest {

    @Autowired
    MockMvc mvc;

    @Test
    void apiNeedsThePasscodeWhenOneIsConfigured() throws Exception {
        mvc.perform(get("/api/splits")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/splits").header("X-Access-Token", "wrong")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/splits").header("X-Access-Token", "s3cret")).andExpect(status().isOk());
    }
}
