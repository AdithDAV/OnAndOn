package com.onandon.day;

import java.time.LocalDate;
import java.util.List;

/** End-of-day totals. Deliberately has no list of foods. */
public record DaySummary(LocalDate date, int caloriesEaten, double protein, double proteinTarget, double fiber,
                         double fiberTarget, double carbs, double fat, double addedSugar,
                         Integer totalBurned, Integer activeCalories, Integer adjustedBurn,
                         Integer balance, BalanceType balanceType, Integer balanceAmount,
                         Verdict verdict, List<String> reasons, int workoutSets) {
}
