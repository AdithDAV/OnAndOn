package com.fittrack.summary;

import com.fittrack.activity.DailyActivity;
import com.fittrack.food.FoodEntry;
import com.fittrack.profile.Profile;
import com.fittrack.profile.Sex;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure calculation of the daily summary. No database access, so it is easy to test.
 *
 * <p>Rules:
 * <ul>
 *   <li>Adjusted burn = resting (total - active) + active x activeBurnFactor.</li>
 *   <li>No watch numbers: estimate with Mifflin-St Jeor x 1.2 when the profile has age, height and weight.</li>
 *   <li>Good day = calories at or under target, protein at least 80% of target, and not in a surplus.</li>
 * </ul>
 */
@Component
public class SummaryCalculator {

    static final double SEDENTARY_MULTIPLIER = 1.2;
    static final double PROTEIN_SHARE_FOR_GOOD_DAY = 0.8;

    public DailySummary calculate(LocalDate date, List<FoodEntry> foods, DailyActivity activity,
                                  Profile profile, int workoutsLogged) {
        int eaten = foods.stream().mapToInt(FoodEntry::getCalories).sum();
        double protein = round1(foods.stream().mapToDouble(FoodEntry::getProteinG).sum());
        double fiber = round1(foods.stream().mapToDouble(FoodEntry::getFiberG).sum());

        Integer total = activity == null ? null : activity.getTotalBurned();
        Integer active = activity == null ? null : activity.getActiveCalories();

        Integer adjusted = null;
        boolean estimated = false;
        if (total != null) {
            int activePart = active == null ? 0 : Math.min(active, total);
            int resting = total - activePart;
            adjusted = (int) Math.round(resting + activePart * profile.getActiveBurnFactor());
        } else {
            Integer estimate = estimateBurn(profile);
            if (estimate != null) {
                adjusted = estimate;
                estimated = true;
            }
        }

        Integer balance = adjusted == null ? null : adjusted - eaten;
        String balanceLabel = balance == null ? null : (balance >= 0 ? "DEFICIT" : "SURPLUS");

        List<String> reasons = new ArrayList<>();
        Verdict verdict;
        if (foods.isEmpty()) {
            verdict = Verdict.NO_DATA;
            reasons.add("No food logged yet");
        } else {
            boolean good = true;
            if (eaten > profile.getDailyCalorieTarget()) {
                good = false;
                reasons.add("Over your " + profile.getDailyCalorieTarget() + " kcal target by "
                        + (eaten - profile.getDailyCalorieTarget()) + " kcal");
            }
            if (protein < profile.getProteinTargetG() * PROTEIN_SHARE_FOR_GOOD_DAY) {
                good = false;
                reasons.add("Protein was " + Math.round(protein) + " g, under "
                        + Math.round(profile.getProteinTargetG() * PROTEIN_SHARE_FOR_GOOD_DAY) + " g");
            }
            if (balance != null && balance < 0) {
                good = false;
                reasons.add("Ate " + (-balance) + " kcal more than you burned (surplus)");
            }
            verdict = good ? Verdict.GOOD : Verdict.BAD;
            if (good) {
                reasons.add(balance != null
                        ? "In a " + balance + " kcal deficit with enough protein"
                        : "Within target with enough protein");
            }
        }
        if (adjusted == null) {
            reasons.add("Log your Apple Watch burn (or fill in your profile) to see your deficit");
        }

        return new DailySummary(date, eaten, protein, fiber, total, active, adjusted, estimated,
                balance, balanceLabel, verdict, List.copyOf(reasons),
                profile.getDailyCalorieTarget(), profile.getProteinTargetG(), profile.getFiberTargetG(),
                workoutsLogged);
    }

    /** Mifflin-St Jeor resting burn x sedentary multiplier, or null if the profile is incomplete. */
    Integer estimateBurn(Profile profile) {
        if (profile.getAge() == null || profile.getHeightCm() == null || profile.getCurrentWeightKg() == null) {
            return null;
        }
        double base = 10 * profile.getCurrentWeightKg() + 6.25 * profile.getHeightCm() - 5 * profile.getAge();
        double sexOffset = profile.getSex() == Sex.MALE ? 5 : profile.getSex() == Sex.FEMALE ? -161 : -78;
        return (int) Math.round((base + sexOffset) * SEDENTARY_MULTIPLIER);
    }

    private static double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
