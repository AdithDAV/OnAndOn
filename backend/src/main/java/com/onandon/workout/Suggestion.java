package com.onandon.workout;

import java.util.List;

/** The suggested exercise for one region, plus swaps that use the same available equipment. */
public record Suggestion(String region, String muscleGroup, Exercise exercise, List<Exercise> alternatives) {
}
