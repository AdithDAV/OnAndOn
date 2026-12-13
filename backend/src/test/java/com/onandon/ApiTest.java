package com.onandon;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:api;DB_CLOSE_DELAY=-1",
        "onandon.personal-stats-file=does-not-exist.json"})
@AutoConfigureMockMvc
class ApiTest {

    @Autowired
    MockMvc mvc;

    @Test
    void listsTheFourSplits() throws Exception {
        mvc.perform(get("/api/splits"))
                .andExpect(jsonPath("$[*].id", contains("CHEST_BICEPS", "BACK_TRICEPS", "SHOULDERS", "LEGS")));
    }

    @Test
    void suggestsExercisesForAvailableMachinesOnly() throws Exception {
        mvc.perform(get("/api/exercises/suggest").param("split", "CHEST_BICEPS").param("equipment", "CABLE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].exercise.equipment", everyItem(is("CABLE"))))
                .andExpect(jsonPath("$[0].exercise.cues", not(empty())))
                .andExpect(jsonPath("$[0].exercise.feelIt", not(emptyString())));
    }

    @Test
    void filtersExercisesByRegion() throws Exception {
        mvc.perform(get("/api/exercises").param("split", "LEGS").param("region", "Calves"))
                .andExpect(jsonPath("$[*].region", everyItem(is("Calves"))))
                .andExpect(jsonPath("$", hasSize(greaterThan(1))));
    }

    @Test
    void unknownFoodsComeBackFlaggedForEditing() throws Exception {
        mvc.perform(post("/api/meals/estimate").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ingredients\":\"120g mystery stew\"}"))
                .andExpect(jsonPath("$[0].recognized", is(false)))
                .andExpect(jsonPath("$[0].grams", is(120.0)));
    }

    @Test
    void editedItemsAreSavedAsTyped() throws Exception {
        String meal = """
                {"date":"2031-05-01","name":"Lunch","items":[
                 {"name":"homemade stew","grams":300,"calories":450,"protein":30,"carbs":40,"fat":15,
                  "fiber":6,"addedSugar":0,"estimated":true,"recognized":true}]}""";
        mvc.perform(post("/api/meals").contentType(MediaType.APPLICATION_JSON).content(meal))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.calories", is(450)));
        mvc.perform(get("/api/days/2031-05-01/summary"))
                .andExpect(jsonPath("$.caloriesEaten", is(450)))
                .andExpect(jsonPath("$.fiber", is(6.0)))
                .andExpect(jsonPath("$.verdict", is("PENDING")));
    }

    @Test
    void burnIsEmptyUntilEnteredThenRoundTrips() throws Exception {
        mvc.perform(get("/api/days/2031-05-05/burn")).andExpect(status().isNoContent());
        mvc.perform(put("/api/days/2031-05-05/burn").contentType(MediaType.APPLICATION_JSON)
                .content("{\"totalBurn\":2800,\"activeBurn\":700}")).andExpect(status().isOk());
        mvc.perform(get("/api/days/2031-05-05/burn")).andExpect(jsonPath("$.activeBurn", is(700)));
    }

    @Test
    void rejectsActiveBurnAboveTotal() throws Exception {
        mvc.perform(put("/api/days/2031-05-02/burn").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"totalBurn\":500,\"activeBurn\":900}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsSetsForUnknownExercises() throws Exception {
        String created = mvc.perform(post("/api/workouts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"2031-05-03\",\"split\":\"LEGS\"}"))
                .andReturn().getResponse().getContentAsString();
        String id = created.replaceAll(".*\"id\":(\\d+).*", "$1");
        mvc.perform(post("/api/workouts/" + id + "/sets").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"exerciseId\":\"nope\",\"reps\":5,\"weight\":10,\"unit\":\"kg\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void numbersSetsPerExercise() throws Exception {
        String created = mvc.perform(post("/api/workouts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"2031-05-04\",\"split\":\"SHOULDERS\"}"))
                .andReturn().getResponse().getContentAsString();
        String id = created.replaceAll(".*\"id\":(\\d+).*", "$1");
        String set = "{\"exerciseId\":\"db-lateral-raise\",\"reps\":12,\"weight\":10,\"unit\":\"kg\"}";
        mvc.perform(post("/api/workouts/" + id + "/sets").contentType(MediaType.APPLICATION_JSON).content(set));
        mvc.perform(post("/api/workouts/" + id + "/sets").contentType(MediaType.APPLICATION_JSON).content(set))
                .andExpect(jsonPath("$.setNumber", is(2)));
    }

    @Test
    void photoEndpointExplainsWhenRecognitionIsNotConfigured() throws Exception {
        mvc.perform(multipart("/api/meals/estimate-photo")
                        .file(new MockMultipartFile("photo", "plate.jpg", "image/jpeg", new byte[]{1, 2, 3})))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.configured", is(false)))
                .andExpect(jsonPath("$.message", containsString("grams")));
    }

    @Test
    void personalStatsFallBackToDefaultsWhenNoLocalFile() throws Exception {
        mvc.perform(get("/api/days/stats"))
                .andExpect(jsonPath("$.fromLocalFile", is(false)))
                .andExpect(jsonPath("$.proteinTarget", is(144.0)));
    }
}
