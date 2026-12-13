package com.onandon;

import com.onandon.nutrition.PhotoAnalyzer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/** A key without a model keeps photos off instead of guessing a model. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:wiring-no-model;DB_CLOSE_DELAY=-1",
        "onandon.personal-stats-file=does-not-exist.json",
        "onandon.anthropic.api-key=test-key-not-real",
        "onandon.anthropic.model="})
class PhotoEstimateKeyWithoutModelTest {

    @Autowired PhotoAnalyzer analyzer;

    @Test
    void photosStayOff() {
        assertThat(analyzer.isConfigured()).isFalse();
    }
}
