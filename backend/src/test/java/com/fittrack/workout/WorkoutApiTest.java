package com.fittrack.workout;

import com.fittrack.ApiTestSupport;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class WorkoutApiTest extends ApiTestSupport {

    private long startSession(String date, String day) throws Exception {
        String body = mvc.perform(post("/api/workouts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"" + date + "\",\"splitDay\":\"" + day + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private void logSet(long sessionId, String exerciseId, int reps, double weightLb) throws Exception {
        mvc.perform(post("/api/workouts/" + sessionId + "/sets").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"exerciseId\":\"" + exerciseId + "\",\"reps\":" + reps + ",\"weight\":" + weightLb + "}"))
                .andExpect(status().isCreated());
    }

    @Test
    void startsASessionAndLogsSetsInPounds() throws Exception {
        long id = startSession("2026-12-10", "CHEST_BICEPS");
        logSet(id, "pec-deck", 15, 70);
        logSet(id, "pec-deck", 14, 70);

        mvc.perform(get("/api/workouts/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.splitDay").value("CHEST_BICEPS"))
                .andExpect(jsonPath("$.sets", hasSize(2)))
                .andExpect(jsonPath("$.sets[0].exerciseName").value("Pec Deck Fly"))
                .andExpect(jsonPath("$.sets[0].setNumber").value(1))
                .andExpect(jsonPath("$.sets[1].setNumber").value(2))
                .andExpect(jsonPath("$.sets[0].weightKg", closeTo(31.75, 0.01)));
    }

    @Test
    void rejectsUnknownExercise() throws Exception {
        long id = startSession("2026-12-10", "LEGS");
        mvc.perform(post("/api/workouts/" + id + "/sets").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"exerciseId\":\"made-up\",\"reps\":10,\"weight\":50}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsNegativeReps() throws Exception {
        long id = startSession("2026-12-10", "LEGS");
        mvc.perform(post("/api/workouts/" + id + "/sets").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"exerciseId\":\"leg-press\",\"reps\":-1,\"weight\":50}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingSessionIs404() throws Exception {
        mvc.perform(get("/api/workouts/999")).andExpect(status().isNotFound());
    }

    @Test
    void deletesASetAndRenumbersTheRest() throws Exception {
        long id = startSession("2026-12-10", "LEGS");
        logSet(id, "leg-press", 12, 180);
        logSet(id, "leg-press", 11, 180);
        logSet(id, "leg-press", 10, 180);
        String body = mvc.perform(get("/api/workouts/" + id)).andReturn().getResponse().getContentAsString();
        Number firstSetId = JsonPath.read(body, "$.sets[0].id");

        mvc.perform(delete("/api/workouts/" + id + "/sets/" + firstSetId)).andExpect(status().isNoContent());

        mvc.perform(get("/api/workouts/" + id))
                .andExpect(jsonPath("$.sets", hasSize(2)))
                .andExpect(jsonPath("$.sets[0].setNumber").value(1))
                .andExpect(jsonPath("$.sets[0].reps").value(11));
    }

    @Test
    void finishesASession() throws Exception {
        long id = startSession("2026-12-10", "SHOULDERS");
        mvc.perform(put("/api/workouts/" + id + "/finish"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.endedAt").exists());
    }

    @Test
    void todaysPlanFollowsTheRotationAndGivesOverloadHints() throws Exception {
        long id = startSession("2026-12-10", "CHEST_BICEPS");
        logSet(id, "machine-chest-press", 12, 70);
        logSet(id, "machine-chest-press", 12, 70);
        logSet(id, "machine-chest-press", 12, 70);

        // After chest day comes back + triceps.
        mvc.perform(get("/api/workouts/plan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.day").value("BACK_TRICEPS"))
                .andExpect(jsonPath("$.lastTrained").value("CHEST_BICEPS"));

        // Asking for chest day with machines shows the chest press hint from last time.
        mvc.perform(get("/api/workouts/plan").param("day", "CHEST_BICEPS").param("equipment", "MACHINE"))
                .andExpect(jsonPath("$.exercises[?(@.exercise.id == 'machine-chest-press')].hint.message")
                        .value(org.hamcrest.Matchers.hasItem(containsString("75 lb"))));
    }

    @Test
    void exerciseHistoryGroupsSetsBySession() throws Exception {
        long first = startSession("2026-12-03", "CHEST_BICEPS");
        logSet(first, "pec-deck", 12, 60);
        long second = startSession("2026-12-10", "CHEST_BICEPS");
        logSet(second, "pec-deck", 15, 70);

        mvc.perform(get("/api/exercises/pec-deck/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessions", hasSize(2)))
                .andExpect(jsonPath("$.sessions[0].date").value("2026-12-10"));
    }

    @Test
    void listsSessionsInADateRange() throws Exception {
        startSession("2026-12-01", "LEGS");
        startSession("2026-12-10", "SHOULDERS");

        mvc.perform(get("/api/workouts").param("from", "2026-12-05").param("to", "2026-12-31"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].splitDay").value("SHOULDERS"));
    }

    @Test
    void alternativesForAMachineYouDoNotHave() throws Exception {
        mvc.perform(get("/api/exercises/pec-deck/alternatives").param("equipment", "CABLE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].equipment").value("CABLE"))
                .andExpect(jsonPath("$[0].region").value("Middle chest"));
    }
}
