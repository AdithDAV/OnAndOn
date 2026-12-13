package com.fittrack.profile;

import com.fittrack.ApiTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProfileApiTest extends ApiTestSupport {

    @Test
    void startsWithSensibleDefaults() throws Exception {
        mvc.perform(get("/api/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dailyCalorieTarget").value(1800))
                .andExpect(jsonPath("$.weightUnit").value("LB"))
                .andExpect(jsonPath("$.activeBurnFactor").value(0.8));
    }

    @Test
    void savesGoalsAndPreferences() throws Exception {
        // Made-up numbers: real body stats are never committed.
        mvc.perform(put("/api/profile").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"Test User","age":30,"heightCm":175,"currentWeightKg":90,"goalWeightKg":80,
                         "goalDate":"2027-06-01","weightUnit":"KG","dailyCalorieTarget":2000,"proteinTargetG":120,
                         "fiberTargetG":30,"addedSugarLimitG":25,"stepGoal":8000,"activeBurnFactor":0.75,
                         "dietaryNotes":"No beef","availableEquipment":["CABLE","DUMBBELL"]}"""))
                .andExpect(status().isOk());

        mvc.perform(get("/api/profile"))
                .andExpect(jsonPath("$.goalDate").value("2027-06-01"))
                .andExpect(jsonPath("$.dietaryNotes").value("No beef"))
                .andExpect(jsonPath("$.availableEquipment.length()").value(2))
                .andExpect(jsonPath("$.stepGoal").value(8000));
    }

    @Test
    void rejectsAnImpossibleBurnFactor() throws Exception {
        mvc.perform(put("/api/profile").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"activeBurnFactor\":3,\"dailyCalorieTarget\":1800}"))
                .andExpect(status().isBadRequest());
    }
}
