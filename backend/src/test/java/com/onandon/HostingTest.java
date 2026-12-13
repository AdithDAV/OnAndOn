package com.onandon;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** The phone app on GitHub Pages calling the API on Render, with the passcode switched on. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:hosting;DB_CLOSE_DELAY=-1",
        "onandon.personal-stats-file=does-not-exist.json",
        "onandon.access-token=pass-123",
        "onandon.allowed-origins=https://adithdav.github.io"})
@AutoConfigureMockMvc
class HostingTest {

    static final String PAGES = "https://adithdav.github.io";

    @Autowired MockMvc mvc;

    @Test
    void healthCheckWorksWithoutThePasscodeSoRenderCanSeeTheServer() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk());
    }

    @Test
    void thePagesSiteCanAskToSendThePasscode() throws Exception {
        mvc.perform(options("/api/splits")
                        .header("Origin", PAGES)
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "X-Access-Token"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", PAGES));
    }

    @Test
    void withThePasscodeThePagesSiteGetsData() throws Exception {
        mvc.perform(get("/api/splits").header("Origin", PAGES).header("X-Access-Token", "pass-123"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", PAGES));
    }

    @Test
    void withoutThePasscodeThePhoneSeesA401ItCanRead() throws Exception {
        mvc.perform(get("/api/splits").header("Origin", PAGES))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("Access-Control-Allow-Origin", PAGES));
    }

    @Test
    void otherSitesAreRefused() throws Exception {
        mvc.perform(get("/api/splits").header("Origin", "https://example.com").header("X-Access-Token", "pass-123"))
                .andExpect(status().isForbidden());
    }
}
