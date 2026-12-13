package com.fittrack.summary;

import com.fittrack.activity.DailyActivity;
import com.fittrack.food.FoodEntry;
import com.fittrack.food.MealType;
import com.fittrack.profile.Profile;
import com.fittrack.profile.Sex;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SummaryCalculatorTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 13);
    private final SummaryCalculator calculator = new SummaryCalculator();
    private Profile profile;

    @BeforeEach
    void setUp() {
        profile = Profile.defaults(); // 1800 kcal, 90 g protein, 30 g fiber, factor 0.8
    }

    private FoodEntry food(int calories, double protein, double fiber) {
        return new FoodEntry(DAY, MealType.LUNCH, "Meal", calories, protein, fiber);
    }

    @Test
    void addsUpCaloriesProteinAndFiber() {
        DailySummary s = calculator.calculate(DAY,
                List.of(food(500, 40, 8), food(700, 35, 10)), null, profile, 0);

        assertThat(s.caloriesEaten()).isEqualTo(1200);
        assertThat(s.proteinG()).isEqualTo(75.0);
        assertThat(s.fiberG()).isEqualTo(18.0);
    }

    @Test
    void adjustedBurnKeepsRestingAndDiscountsActive() {
        // total 2800 = 2200 resting + 600 active; adjusted = 2200 + 600 * 0.8 = 2680
        DailySummary s = calculator.calculate(DAY,
                List.of(food(1600, 90, 30)), new DailyActivity(DAY, 2800, 600), profile, 1);

        assertThat(s.totalBurned()).isEqualTo(2800);
        assertThat(s.activeCalories()).isEqualTo(600);
        assertThat(s.adjustedBurn()).isEqualTo(2680);
        assertThat(s.burnEstimated()).isFalse();
    }

    @Test
    void positiveBalanceIsADeficit() {
        DailySummary s = calculator.calculate(DAY,
                List.of(food(1600, 90, 30)), new DailyActivity(DAY, 2800, 600), profile, 1);

        assertThat(s.balance()).isEqualTo(1080);
        assertThat(s.balanceLabel()).isEqualTo("DEFICIT");
    }

    @Test
    void eatingMoreThanTheBurnIsASurplusAndABadDay() {
        DailySummary s = calculator.calculate(DAY,
                List.of(food(3000, 100, 30)), new DailyActivity(DAY, 2800, 600), profile, 0);

        assertThat(s.balance()).isEqualTo(-320);
        assertThat(s.balanceLabel()).isEqualTo("SURPLUS");
        assertThat(s.verdict()).isEqualTo(Verdict.BAD);
        assertThat(s.reasons()).anyMatch(r -> r.contains("surplus"));
    }

    @Test
    void goodDayNeedsDeficitWithinTargetAndEnoughProtein() {
        DailySummary s = calculator.calculate(DAY,
                List.of(food(1700, 85, 28)), new DailyActivity(DAY, 2600, 500), profile, 1);

        assertThat(s.verdict()).isEqualTo(Verdict.GOOD);
    }

    @Test
    void lowProteinMakesItABadDayEvenInADeficit() {
        DailySummary s = calculator.calculate(DAY,
                List.of(food(1500, 40, 30)), new DailyActivity(DAY, 2600, 500), profile, 1);

        assertThat(s.verdict()).isEqualTo(Verdict.BAD);
        assertThat(s.reasons()).anyMatch(r -> r.toLowerCase().contains("protein"));
    }

    @Test
    void goingOverTheCalorieTargetMakesItABadDay() {
        DailySummary s = calculator.calculate(DAY,
                List.of(food(2100, 95, 30)), new DailyActivity(DAY, 3200, 900), profile, 1);

        assertThat(s.verdict()).isEqualTo(Verdict.BAD);
        assertThat(s.reasons()).anyMatch(r -> r.contains("target"));
    }

    @Test
    void noFoodLoggedMeansNoVerdict() {
        DailySummary s = calculator.calculate(DAY, List.of(), new DailyActivity(DAY, 2600, 500), profile, 0);

        assertThat(s.verdict()).isEqualTo(Verdict.NO_DATA);
    }

    @Test
    void estimatesBurnFromProfileWhenNoWatchDataIsLogged() {
        profile.setAge(25);
        profile.setHeightCm(182.0);
        profile.setCurrentWeightKg(110.0);
        profile.setSex(Sex.MALE);
        // Mifflin-St Jeor: 10*110 + 6.25*182 - 5*25 + 5 = 2117.5; x1.2 sedentary = 2541
        DailySummary s = calculator.calculate(DAY, List.of(food(1700, 90, 30)), null, profile, 0);

        assertThat(s.burnEstimated()).isTrue();
        assertThat(s.adjustedBurn()).isEqualTo(2541);
        assertThat(s.totalBurned()).isNull();
        assertThat(s.balance()).isEqualTo(841);
    }

    @Test
    void leavesBalanceEmptyWhenBurnCannotBeKnown() {
        DailySummary s = calculator.calculate(DAY, List.of(food(1700, 90, 30)), null, profile, 0);

        assertThat(s.adjustedBurn()).isNull();
        assertThat(s.balance()).isNull();
        assertThat(s.balanceLabel()).isNull();
        assertThat(s.reasons()).anyMatch(r -> r.contains("burn"));
    }

    @Test
    void totalOnlyWithoutActiveUsesTotalAsAdjustedBurn() {
        DailySummary s = calculator.calculate(DAY, List.of(food(1700, 90, 30)),
                new DailyActivity(DAY, 2500, null), profile, 0);

        assertThat(s.adjustedBurn()).isEqualTo(2500);
    }
}
