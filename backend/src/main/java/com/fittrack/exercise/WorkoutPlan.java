package com.fittrack.exercise;

import java.util.List;

/** One exercise per muscle region, in the order to do them. */
public record WorkoutPlan(SplitDay day, String label, List<Exercise> exercises, List<String> missingRegions) {
}
