package com.onandon.day;

/**
 * Personal body stats and targets. Loaded from a gitignored local file (personal-stats.local.json).
 *
 * @param rangeMin           CUT: smallest deficit that counts; BULK: smallest surplus; MAINTAIN: unused
 * @param rangeMax           CUT: largest healthy deficit; BULK: largest surplus; MAINTAIN: allowed swing either way
 * @param activeBurnDiscount share of watch "active" calories to ignore (watches tend to over-count)
 */
public record PersonalStats(double weightKg, double heightCm, int age, String sex, Goal goal,
                            double proteinPerKg, double fiberTarget, int rangeMin, int rangeMax,
                            double activeBurnDiscount) {

    public static PersonalStats defaults() {
        return new PersonalStats(80, 178, 30, "male", Goal.CUT, 1.8, 30, 300, 1000, 0.25);
    }

    public double proteinTarget() {
        return Math.round(weightKg * proteinPerKg);
    }
}
