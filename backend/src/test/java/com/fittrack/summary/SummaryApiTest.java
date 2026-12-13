package com.fittrack.summary;

import com.fittrack.ApiTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasKey;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SummaryApiTest extends ApiTestSupport {

    @Test
    void endOfDaySummaryUsesFoodAndWatchNumbers() throws Exception {
        mvc.perform(post("/api/food").contentType(MediaType.APPLICATION_JSON).content("""
                {"date":"2026-12-12","mealType":"LUNCH","name":"Cava bowl","calories":1020,"proteinG":40,"fiberG":15}"""));
        mvc.perform(post("/api/food").contentType(MediaType.APPLICATION_JSON).content("""
                {"date":"2026-12-12","mealType":"DINNER","name":"Protein shake","calories":451,"proteinG":46,"fiberG":3}"""));
        mvc.perform(put("/api/activity/2026-12-12").contentType(MediaType.APPLICATION_JSON)
                .content("{\"totalBurned\":2900,\"activeCalories\":700,\"steps\":9500}"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/summary/2026-12-12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.caloriesEaten").value(1471))
                .andExpect(jsonPath("$.proteinG").value(86.0))
                .andExpect(jsonPath("$.fiberG").value(18.0))
                .andExpect(jsonPath("$.totalBurned").value(2900))
                .andExpect(jsonPath("$.activeCalories").value(700))
                .andExpect(jsonPath("$.adjustedBurn").value(2760))
                .andExpect(jsonPath("$.balance").value(1289))
                .andExpect(jsonPath("$.balanceLabel").value("DEFICIT"))
                .andExpect(jsonPath("$.verdict").value("GOOD"))
                // The summary never lists the foods.
                .andExpect(jsonPath("$", not(hasKey("items"))))
                .andExpect(jsonPath("$", not(hasKey("foods"))));
    }

    @Test
    void weekViewReturnsOneSummaryPerDay() throws Exception {
        mvc.perform(get("/api/summary").param("from", "2026-12-06").param("to", "2026-12-12"))
                .andExpect(jsonPath("$", hasSize(7)))
                .andExpect(jsonPath("$[0].date").value("2026-12-06"))
                .andExpect(jsonPath("$[0].verdict").value("NO_DATA"));
    }

    @Test
    void activityRejectsNegativeNumbers() throws Exception {
        mvc.perform(put("/api/activity/2026-12-12").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"totalBurned\":-5}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void weighInIsSavedInTheProfileUnitAndShowsInTheTrend() throws Exception {
        mvc.perform(put("/api/activity/2026-12-12").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"weight\":220}"))
                .andExpect(jsonPath("$.weightKg").value(org.hamcrest.Matchers.closeTo(99.79, 0.01)));

        mvc.perform(get("/api/activity").param("from", "2026-12-01").param("to", "2026-12-31"))
                .andExpect(jsonPath("$", hasSize(1)));
    }
}
