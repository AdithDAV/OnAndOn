package com.fittrack.workout;

import java.time.LocalDate;
import java.util.List;

public record ExerciseHistory(String exerciseId, List<Day> sessions) {
    public record Day(LocalDate date, Long sessionId, List<WorkoutSet> sets) {
    }
}
