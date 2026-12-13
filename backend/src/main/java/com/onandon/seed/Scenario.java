package com.onandon.seed;

import com.onandon.day.BalanceType;
import com.onandon.day.Verdict;
import com.onandon.workout.Split;

import java.util.List;

/**
 * A sample day: meals as ingredient text, Apple Watch burn and a workout. Used both to seed the
 * dev database and as end-to-end test scenarios (with the expected verdict).
 */
public record Scenario(String name, String description, int dayOffset, List<MealSpec> meals, BurnSpec burn,
                       WorkoutSpec workout, Expect expect) {

    public record MealSpec(String name, String ingredients) {
    }

    public record BurnSpec(int totalBurn, int activeBurn) {
    }

    public record WorkoutSpec(Split split, List<SetSpec> sets) {
    }

    public record SetSpec(String exerciseId, int reps, double weight, String unit) {
    }

    public record Expect(Verdict verdict, BalanceType balanceType) {
    }

    @Override
    public String toString() {
        return name;
    }
}
