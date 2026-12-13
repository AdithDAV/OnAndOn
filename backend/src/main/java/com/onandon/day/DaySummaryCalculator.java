package com.onandon.day;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DaySummaryCalculator {

    private static final double PROTEIN_TOLERANCE = 0.9;

    public DaySummary summarize(DayIntake intake, BurnEntry burn, PersonalStats stats) {
        return summarize(null, intake, burn, stats, 0);
    }

    public DaySummary summarize(LocalDate date, DayIntake intake, BurnEntry burn, PersonalStats stats, int workoutSets) {
        double proteinTarget = stats.proteinTarget();
        List<String> reasons = new ArrayList<>();
        Integer total = null, active = null, adjusted = null, balance = null, amount = null;
        BalanceType type = null;
        Verdict verdict;

        if (burn == null) {
            verdict = Verdict.PENDING;
            reasons.add("Add your Apple Watch total and active calories to get a verdict");
        } else {
            total = burn.totalBurn();
            active = burn.activeBurn();
            adjusted = (int) Math.round(total - active * stats.activeBurnDiscount());
            balance = intake.calories() - adjusted;
            type = balance <= 0 ? BalanceType.DEFICIT : BalanceType.SURPLUS;
            amount = Math.abs(balance);

            boolean energyOk = switch (stats.goal()) {
                case CUT -> {
                    if (type == BalanceType.SURPLUS) {
                        reasons.add("Ate " + amount + " kcal surplus on a cut");
                        yield false;
                    } else if (amount < stats.rangeMin()) {
                        reasons.add("Deficit of " + amount + " kcal is below the " + stats.rangeMin() + " kcal goal");
                        yield false;
                    } else if (amount > stats.rangeMax()) {
                        reasons.add("Deficit of " + amount + " kcal is too aggressive (over " + stats.rangeMax() + ")");
                        yield false;
                    }
                    reasons.add("Deficit of " + amount + " kcal is on target");
                    yield true;
                }
                case MAINTAIN -> {
                    if (amount > stats.rangeMax()) {
                        reasons.add(amount + " kcal " + type.name().toLowerCase() + " is outside maintenance (±" + stats.rangeMax() + ")");
                        yield false;
                    }
                    reasons.add("Within ±" + stats.rangeMax() + " kcal of maintenance");
                    yield true;
                }
                case BULK -> {
                    if (type == BalanceType.DEFICIT || amount < stats.rangeMin()) {
                        reasons.add("Surplus too small for a bulk");
                        yield false;
                    } else if (amount > stats.rangeMax()) {
                        reasons.add("Surplus of " + amount + " kcal is more than " + stats.rangeMax());
                        yield false;
                    }
                    reasons.add("Surplus of " + amount + " kcal is on target");
                    yield true;
                }
            };

            boolean proteinOk = intake.protein() >= proteinTarget * PROTEIN_TOLERANCE;
            reasons.add("Protein " + Math.round(intake.protein()) + " g of " + Math.round(proteinTarget) + " g target"
                    + (proteinOk ? "" : " — too low"));
            verdict = energyOk && proteinOk ? Verdict.GOOD : Verdict.BAD;
        }
        if (intake.fiber() < stats.fiberTarget()) {
            reasons.add("Fiber " + Math.round(intake.fiber()) + " g is under " + Math.round(stats.fiberTarget()) + " g");
        }

        return new DaySummary(date, intake.calories(), round1(intake.protein()), proteinTarget, round1(intake.fiber()),
                stats.fiberTarget(), round1(intake.carbs()), round1(intake.fat()), round1(intake.addedSugar()),
                total, active, adjusted, balance, type, amount, verdict, reasons, workoutSets);
    }

    private static double round1(double v) {
        return Math.round(v * 10) / 10.0;
    }
}
