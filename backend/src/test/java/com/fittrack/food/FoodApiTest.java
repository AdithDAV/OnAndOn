package com.fittrack.food;

import com.fittrack.ApiTestSupport;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FoodApiTest extends ApiTestSupport {

    /** The protein shake from the calorie chats: five ingredients weighed in grams. */
    static final String PROTEIN_SHAKE = """
            {"date":"2026-12-12","mealType":"BREAKFAST","name":"Protein shake","source":"MANUAL","items":[
              {"name":"Oikos Triple Zero yogurt","grams":130.7,"calories":77,"proteinG":15,"carbsG":7,"fatG":0,"fiberG":0,"addedSugarG":0},
              {"name":"Amul Gold 6% milk","grams":155,"calories":135,"proteinG":5,"carbsG":7,"fatG":9.3,"fiberG":0,"addedSugarG":0},
              {"name":"Macadamia milk","grams":30.6,"calories":7,"proteinG":0,"carbsG":0,"fatG":0.7,"fiberG":0,"addedSugarG":0},
              {"name":"Whey protein","grams":32,"calories":125,"proteinG":24.7,"carbsG":3,"fatG":1.6,"fiberG":0,"addedSugarG":0},
              {"name":"Banana","grams":120,"calories":107,"proteinG":1.3,"carbsG":25,"fatG":0.4,"fiberG":3.1,"addedSugarG":0}
            ]}""";

    @Test
    void mealTotalsComeFromItsItems() throws Exception {
        mvc.perform(post("/api/food").contentType(MediaType.APPLICATION_JSON).content(PROTEIN_SHAKE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.calories").value(451))
                .andExpect(jsonPath("$.proteinG", closeTo(46.0, 0.01)))
                .andExpect(jsonPath("$.carbsG", closeTo(42.0, 0.01)))
                .andExpect(jsonPath("$.fatG", closeTo(12.0, 0.01)))
                .andExpect(jsonPath("$.fiberG", closeTo(3.1, 0.01)))
                .andExpect(jsonPath("$.items", hasSize(5)));
    }

    @Test
    void quickEntryWithoutItemsKeepsTheTypedTotals() throws Exception {
        mvc.perform(post("/api/food").contentType(MediaType.APPLICATION_JSON).content("""
                        {"date":"2026-12-12","mealType":"DINNER","name":"Domino's medium stuffed crust, 2 slices",
                         "calories":480,"proteinG":20,"carbsG":56,"fatG":20,"fiberG":3}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.calories").value(480))
                .andExpect(jsonPath("$.items", hasSize(0)));
    }

    @Test
    void rejectsAMealWithoutAName() throws Exception {
        mvc.perform(post("/api/food").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"2026-12-12\",\"mealType\":\"LUNCH\",\"name\":\"\",\"calories\":100}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void editingAnItemRecalculatesTheMeal() throws Exception {
        String body = mvc.perform(post("/api/food").contentType(MediaType.APPLICATION_JSON).content(PROTEIN_SHAKE))
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(body, "$.id");
        // Swap the yogurt for a higher calorie brand (the kind of correction made in the chats).
        String edited = PROTEIN_SHAKE.replace("\"Oikos Triple Zero yogurt\",\"grams\":130.7,\"calories\":77",
                "\"Greek yogurt 2%\",\"grams\":130.7,\"calories\":105");

        mvc.perform(put("/api/food/" + id).contentType(MediaType.APPLICATION_JSON).content(edited))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calories").value(479));
    }

    @Test
    void listsADaysMealsAndDeletesOne() throws Exception {
        String body = mvc.perform(post("/api/food").contentType(MediaType.APPLICATION_JSON).content(PROTEIN_SHAKE))
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(body, "$.id");

        mvc.perform(get("/api/food").param("date", "2026-12-12")).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(delete("/api/food/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/food").param("date", "2026-12-12")).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void addedSugarIsTrackedForTheDay() throws Exception {
        mvc.perform(post("/api/food").contentType(MediaType.APPLICATION_JSON).content("""
                        {"date":"2026-12-12","mealType":"DRINK","name":"Electrolyte sachet","items":[
                          {"name":"Electrolyte sachet","calories":60,"addedSugarG":14}]}"""))
                .andExpect(jsonPath("$.addedSugarG", closeTo(14.0, 0.01)));
    }

    @Test
    void photoEstimateSaysClearlyWhenItIsNotSetUp() throws Exception {
        mvc.perform(post("/api/food/estimate").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Cava bowl\"}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").exists());
    }
}
