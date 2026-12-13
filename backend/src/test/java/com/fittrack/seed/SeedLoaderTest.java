package com.fittrack.seed;

import com.fittrack.ApiTestSupport;
import com.fittrack.food.FoodEntryRepository;
import com.fittrack.workout.WorkoutSessionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.closeTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

class SeedLoaderTest extends ApiTestSupport {

    @Autowired SeedLoader loader;
    @Autowired FoodEntryRepository food;
    @Autowired WorkoutSessionRepository sessions;

    @Test
    void sampleWeekLoadsMealsWorkoutsAndWatchNumbers() throws Exception {
        assertThat(loader.loadIfEmpty(new ClassPathResource("sample-data.json"))).isTrue();

        assertThat(food.count()).isEqualTo(4);
        assertThat(sessions.count()).isEqualTo(4);
        // Shake 451 + Cava bowl 930 + electrolyte sachet 60.
        mvc.perform(get("/api/summary/2026-12-12"))
                .andExpect(jsonPath("$.caloriesEaten").value(1441))
                .andExpect(jsonPath("$.adjustedBurn").value(2760))
                .andExpect(jsonPath("$.workoutsLogged").value(1));
        mvc.perform(get("/api/profile")).andExpect(jsonPath("$.name").value("Demo user"));
        // The plan after a shoulders day comes back round to chest and biceps.
        mvc.perform(get("/api/workouts/plan")).andExpect(jsonPath("$.day").value("CHEST_BICEPS"));
        mvc.perform(get("/api/exercises/lat-pulldown/history"))
                .andExpect(jsonPath("$.sessions[0].sets[0].weightKg", closeTo(49.9, 0.1)));
    }

    @Test
    void neverLoadsOverExistingData() throws Exception {
        loader.loadIfEmpty(new ClassPathResource("sample-data.json"));
        assertThat(loader.loadIfEmpty(new ClassPathResource("sample-data.json"))).isFalse();
        assertThat(food.count()).isEqualTo(4);
    }
}
