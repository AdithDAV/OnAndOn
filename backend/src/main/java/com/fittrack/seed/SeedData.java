package com.fittrack.seed;

import com.fittrack.activity.ActivityRequest;
import com.fittrack.exercise.SplitDay;
import com.fittrack.food.FoodEntry;
import com.fittrack.profile.Profile;

import java.time.LocalDate;
import java.util.List;

/** The shape of shared/sample-data.json and of your own gitignored personal-seed.json. */
public record SeedData(Profile profile, List<FoodEntry> food, List<DatedActivity> activity, List<SeedWorkout> workouts) {

    public record DatedActivity(LocalDate date, Integer totalBurned, Integer activeCalories, Integer steps, Double weight) {
        ActivityRequest toRequest() {
            return new ActivityRequest(totalBurned, activeCalories, steps, weight);
        }
    }

    public record SeedWorkout(LocalDate date, SplitDay splitDay, String notes, List<SeedSet> sets) {
    }

    public record SeedSet(String exerciseId, int reps, Double weight, Integer durationSec) {
    }
}
