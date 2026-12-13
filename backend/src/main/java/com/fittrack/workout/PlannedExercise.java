package com.fittrack.workout;

import com.fittrack.exercise.Exercise;
import com.fittrack.exercise.ProgressionHint;

import java.util.List;

public record PlannedExercise(Exercise exercise, ProgressionHint hint, List<WorkoutSet> lastTime) {
}
