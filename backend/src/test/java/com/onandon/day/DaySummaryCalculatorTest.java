package com.onandon.day;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DaySummaryCalculatorTest {

    // 80 kg, cutting, 1.8 g/kg protein => 144 g target; count 75% of watch active calories
    private final PersonalStats cut = new PersonalStats(80, 178, 30, "male", Goal.CUT, 1.8, 30, 300, 1000, 0.25);
    private final DaySummaryCalculator calc = new DaySummaryCalculator();

    private DayIntake intake(int kcal, double protein, double fiber) {
        return new DayIntake(kcal, protein, 200, 60, fiber, 10);
    }

    @Test
    void adjustedBurnDiscountsActiveCalories() {
        DaySummary s = calc.summarize(intake(2000, 150, 30), new BurnEntry(2800, 800), cut);
        assertThat(s.totalBurned()).isEqualTo(2800);
        assertThat(s.activeCalories()).isEqualTo(800);
        assertThat(s.adjustedBurn()).isEqualTo(2600); // 2800 - 0.25 * 800
    }

    @Test
    void deficitIsPositiveWhenEatingLessThanAdjustedBurn() {
        DaySummary s = calc.summarize(intake(2000, 150, 30), new BurnEntry(2800, 800), cut);
        assertThat(s.balance()).isEqualTo(-600);
        assertThat(s.balanceType()).isEqualTo(BalanceType.DEFICIT);
        assertThat(s.balanceAmount()).isEqualTo(600);
    }

    @Test
    void goodDayOnACutNeedsADeficitInRangeAndEnoughProtein() {
        DaySummary s = calc.summarize(intake(2000, 150, 32), new BurnEntry(2800, 800), cut);
        assertThat(s.verdict()).isEqualTo(Verdict.GOOD);
    }

    @Test
    void surplusOnACutIsABadDay() {
        DaySummary s = calc.summarize(intake(3100, 160, 30), new BurnEntry(2800, 800), cut);
        assertThat(s.balanceType()).isEqualTo(BalanceType.SURPLUS);
        assertThat(s.verdict()).isEqualTo(Verdict.BAD);
        assertThat(s.reasons()).anyMatch(r -> r.contains("surplus"));
    }

    @Test
    void lowProteinMakesADeficitDayBad() {
        DaySummary s = calc.summarize(intake(1900, 90, 30), new BurnEntry(2800, 800), cut);
        assertThat(s.verdict()).isEqualTo(Verdict.BAD);
        assertThat(s.reasons()).anyMatch(r -> r.contains("Protein"));
    }

    @Test
    void anOverlyAggressiveDeficitIsBad() {
        DaySummary s = calc.summarize(intake(1200, 150, 30), new BurnEntry(3000, 900), cut);
        assertThat(s.verdict()).isEqualTo(Verdict.BAD);
    }

    @Test
    void withoutWatchBurnTheVerdictIsPending() {
        DaySummary s = calc.summarize(intake(2000, 150, 30), null, cut);
        assertThat(s.verdict()).isEqualTo(Verdict.PENDING);
        assertThat(s.totalBurned()).isNull();
    }

    @Test
    void maintenanceGoalAcceptsSmallSwings() {
        PersonalStats maintain = new PersonalStats(80, 178, 30, "male", Goal.MAINTAIN, 1.6, 30, 0, 250, 0.25);
        DaySummary s = calc.summarize(intake(2700, 140, 30), new BurnEntry(2800, 600), maintain);
        assertThat(s.verdict()).isEqualTo(Verdict.GOOD);
    }

    @Test
    void summaryHasTotalsOnlyAndNoFoodList() {
        assertThat(DaySummary.class.getRecordComponents())
                .extracting(java.lang.reflect.RecordComponent::getName)
                .doesNotContain("items", "foods", "meals");
    }
}
