package com.fittrack.exercise;

import com.fittrack.profile.WeightUnit;

import java.util.List;
import java.util.Objects;

/**
 * Double progression: stay at a weight until every working set reaches the top of the rep
 * range, then add a small step (5 lb / 2.5 kg upper body, 10 lb / 5 kg lower body).
 */
public class ProgressionAdvisor {

    public ProgressionHint advise(Exercise exercise, List<SetResult> lastSession, WeightUnit unit) {
        if (exercise.type() != ExerciseType.STRENGTH) {
            String message = lastSession.isEmpty()
                    ? "Start easy and focus on steady breathing."
                    : "Try to go a little longer than last time.";
            return new ProgressionHint(null, 0, message);
        }

        List<SetResult> weighted = lastSession.stream().filter(s -> s.weightKg() != null).toList();
        if (weighted.isEmpty()) {
            return new ProgressionHint(null, exercise.repsHigh(),
                    "First time: pick a weight you can lift for " + exercise.repsHigh()
                            + " reps with about 2 reps left in the tank.");
        }

        double topKg = weighted.stream().mapToDouble(SetResult::weightKg).max().orElseThrow();
        List<SetResult> topSets = weighted.stream()
                .filter(s -> Math.abs(s.weightKg() - topKg) < 0.01)
                .toList();
        boolean hitTopOfRange = topSets.stream().allMatch(s -> s.reps() >= exercise.repsHigh());

        double topInUnit = roundTo(unit.fromKg(topKg), 0.5);
        if (hitTopOfRange) {
            double step = step(exercise, unit);
            double next = topInUnit + step;
            return new ProgressionHint(unit.toKg(next), exercise.repsLow(),
                    "You hit " + exercise.repsHigh() + " reps on every set last time. Go up to "
                            + format(next) + " " + label(unit) + " for " + exercise.repsLow() + "+ reps.");
        }

        int bestReps = topSets.stream().mapToInt(SetResult::reps).min().orElse(exercise.repsLow());
        int target = Math.min(exercise.repsHigh(), bestReps + 1);
        return new ProgressionHint(unit.toKg(topInUnit), target,
                "Stay at the same weight (" + format(topInUnit) + " " + label(unit)
                        + ") and aim for " + target + " reps on every set.");
    }

    private static double step(Exercise exercise, WeightUnit unit) {
        if (unit == WeightUnit.KG) {
            return exercise.lowerBody() ? 5.0 : 2.5;
        }
        return exercise.lowerBody() ? 10.0 : 5.0;
    }

    private static double roundTo(double value, double increment) {
        return Math.round(value / increment) * increment;
    }

    private static String label(WeightUnit unit) {
        return Objects.equals(unit, WeightUnit.KG) ? "kg" : "lb";
    }

    private static String format(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }
}
