package com.fittrack.summary;

import java.time.LocalDate;
import java.util.List;

/**
 * End-of-day summary. Deliberately has no list of foods: only the totals and the verdict.
 *
 * @param balance        adjusted burn minus calories eaten. Positive is a deficit, negative a surplus.
 * @param burnEstimated  true when no watch numbers were logged and the burn was estimated from the profile.
 */
public record DailySummary(
        LocalDate date,
        int caloriesEaten,
        double proteinG,
        double fiberG,
        Integer totalBurned,
        Integer activeCalories,
        Integer adjustedBurn,
        boolean burnEstimated,
        Integer balance,
        String balanceLabel,
        Verdict verdict,
        List<String> reasons,
        int calorieTarget,
        int proteinTargetG,
        int fiberTargetG,
        int workoutsLogged
) {
}
