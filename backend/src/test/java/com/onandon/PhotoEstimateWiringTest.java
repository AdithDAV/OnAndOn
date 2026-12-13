package com.onandon;

import com.onandon.nutrition.PhotoAnalyzer;
import com.onandon.nutrition.vision.VisionPhotoAnalyzer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/** A key and a model switch photo estimates on. The fake key is never sent: nothing calls the API at start-up. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:wiring;DB_CLOSE_DELAY=-1",
        "onandon.personal-stats-file=does-not-exist.json",
        "onandon.anthropic.api-key=test-key-not-real",
        "onandon.anthropic.model=test-model"})
class PhotoEstimateWiringTest {

    @Autowired PhotoAnalyzer analyzer;

    @Test
    void anApiKeyAndModelTurnOnPhotoEstimates() {
        assertThat(analyzer).isInstanceOf(VisionPhotoAnalyzer.class);
        assertThat(analyzer.isConfigured()).isTrue();
    }
}
