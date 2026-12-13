package com.onandon.scenario;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onandon.seed.Scenario;
import com.onandon.seed.ScenarioLoader;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Plays every sample day (the same files that seed the dev database, plus test-only ones)
 * through the HTTP API the way the phone app does, then checks the end-of-day verdict.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:scenarios;DB_CLOSE_DELAY=-1",
        "onandon.personal-stats-file=does-not-exist.json",
        "onandon.seed=false"})
@AutoConfigureMockMvc
class DevScenarioTest {

    private static final AtomicInteger dayCounter = new AtomicInteger();

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper json;

    static List<Scenario> scenarios() {
        List<Scenario> all = new ArrayList<>(ScenarioLoader.load("classpath:seed/*.json"));
        all.addAll(ScenarioLoader.load("classpath:scenarios/*.json"));
        return all;
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("scenarios")
    void playsSampleDay(Scenario s) throws Exception {
        LocalDate date = LocalDate.of(2030, 1, 1).plusDays(dayCounter.getAndIncrement() * 7L);
        List<String> foodNames = new ArrayList<>();

        for (Scenario.MealSpec meal : s.meals()) {
            String estimate = mvc.perform(post("/api/meals/estimate").contentType(MediaType.APPLICATION_JSON)
                            .content(json.writeValueAsString(Map.of("ingredients", meal.ingredients()))))
                    .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
            JsonNode items = json.readTree(estimate);
            for (JsonNode item : items) {
                assertThat(item.get("recognized").asBoolean()).as("recognized: %s", item.get("name")).isTrue();
                assertThat(item.get("calories").asInt()).as("calories: %s", item.get("name")).isPositive();
                foodNames.add(item.get("name").asText());
            }
            mvc.perform(post("/api/meals").contentType(MediaType.APPLICATION_JSON)
                            .content(json.writeValueAsString(Map.of("date", date.toString(), "name", meal.name(), "items", items))))
                    .andExpect(status().isCreated());
        }

        if (s.burn() != null) {
            mvc.perform(put("/api/days/{d}/burn", date).contentType(MediaType.APPLICATION_JSON)
                            .content(json.writeValueAsString(s.burn())))
                    .andExpect(status().isOk());
        }

        int sets = 0;
        if (s.workout() != null) {
            String created = mvc.perform(post("/api/workouts").contentType(MediaType.APPLICATION_JSON)
                            .content(json.writeValueAsString(Map.of("date", date.toString(), "split", s.workout().split()))))
                    .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
            long id = json.readTree(created).get("id").asLong();
            for (Scenario.SetSpec set : s.workout().sets()) {
                mvc.perform(post("/api/workouts/{id}/sets", id).contentType(MediaType.APPLICATION_JSON)
                                .content(json.writeValueAsString(set)))
                        .andExpect(status().isCreated());
                sets++;
            }
        }

        String body = mvc.perform(get("/api/days/{d}/summary", date))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode summary = json.readTree(body);

        assertThat(summary.get("verdict").asText()).as(body).isEqualTo(s.expect().verdict().name());
        if (s.expect().balanceType() != null) {
            assertThat(summary.get("balanceType").asText()).as(body).isEqualTo(s.expect().balanceType().name());
        }
        assertThat(summary.get("workoutSets").asInt()).isEqualTo(sets);
        for (String food : foodNames) {
            assertThat(body.toLowerCase()).as("summary must not list foods").doesNotContain(food.toLowerCase());
        }
    }
}
