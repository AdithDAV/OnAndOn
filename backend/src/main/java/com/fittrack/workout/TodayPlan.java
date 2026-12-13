package com.fittrack.workout;

import com.fittrack.exercise.SplitDay;

import java.util.List;

public record TodayPlan(SplitDay day, String label, SplitDay lastTrained, List<PlannedExercise> exercises,
                        List<String> missingRegions) {
}
