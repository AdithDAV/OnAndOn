package com.onandon;

import com.onandon.nutrition.PhotoAnalyzer;
import com.onandon.nutrition.claude.ClaudePhotoAnalyzer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/** A key switches Claude on. The fake key is never sent: nothing calls Claude at start-up. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:wiring;DB_CLOSE_DELAY=-1",
        "onandon.personal-stats-file=does-not-exist.json",
        "onandon.anthropic.api-key=test-key-not-real"})
class ClaudeWiringTest {

    @Autowired PhotoAnalyzer analyzer;

    @Test
    void anApiKeyTurnsOnClaudePhotoEstimates() {
        assertThat(analyzer).isInstanceOf(ClaudePhotoAnalyzer.class);
        assertThat(analyzer.isConfigured()).isTrue();
    }
}
