package com.onandon;

import com.onandon.nutrition.MealItem;
import com.onandon.nutrition.PhotoAnalyzer;
import com.onandon.nutrition.PhotoAnalyzer.PhotoAnalysis;
import com.onandon.nutrition.PhotoAnalyzer.PhotoAnalysisException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:photo;DB_CLOSE_DELAY=-1",
        "onandon.personal-stats-file=does-not-exist.json"})
@AutoConfigureMockMvc
class PhotoApiTest {

    @Autowired MockMvc mvc;
    @MockitoBean PhotoAnalyzer analyzer;

    final MockMultipartFile photo = new MockMultipartFile("photo", "plate.jpg", "image/jpeg", new byte[]{1, 2, 3});

    @Test
    void photoEstimateFillsTheEditorWithItemsAndTheirGrams() throws Exception {
        when(analyzer.isConfigured()).thenReturn(true);
        when(analyzer.analyze(any(), eq("image/jpeg"), eq("Cava bowl"))).thenReturn(Optional.of(new PhotoAnalysis("Cava bowl",
                List.of(new MealItem("Saffron basmati rice", 150.0, 210, 4, 45, 1, 1, 0, true, true),
                        new MealItem("Falafel", 60.0, 140, 5, 14, 8, 3, 0, true, true)),
                "Assumed a regular bowl")));

        mvc.perform(multipart("/api/meals/estimate-photo").file(photo).param("hint", "Cava bowl"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.configured", is(true)))
                .andExpect(jsonPath("$.ingredients", is("150g Saffron basmati rice\n60g Falafel")))
                .andExpect(jsonPath("$.items[*].calories", contains(210, 140)))
                .andExpect(jsonPath("$.message", is("Assumed a regular bowl")));
    }

    @Test
    void aFailedEstimateExplainsItselfInsteadOfFailingTheScreen() throws Exception {
        when(analyzer.isConfigured()).thenReturn(true);
        when(analyzer.analyze(any(), any(), any())).thenThrow(new PhotoAnalysisException("Check the ANTHROPIC_API_KEY"));

        mvc.perform(multipart("/api/meals/estimate-photo").file(photo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", empty()))
                .andExpect(jsonPath("$.message", containsString("ANTHROPIC_API_KEY")));
    }
}
