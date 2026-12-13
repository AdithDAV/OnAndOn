package com.fittrack.exercise;

import com.fittrack.profile.WeightUnit;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class ProgressionAdvisorTest {

    private final ExerciseCatalog catalog = ExerciseCatalog.fromClasspath();
    private final ProgressionAdvisor advisor = new ProgressionAdvisor();
    private final Exercise pecDeck = catalog.findById("pec-deck").orElseThrow();      // 12-15 reps, upper body
    private final Exercise legPress = catalog.findById("leg-press").orElseThrow();    // 10-12 reps, lower body
    private final Exercise plank = catalog.findById("plank").orElseThrow();

    private static double lb(double pounds) {
        return WeightUnit.LB.toKg(pounds);
    }

    @Test
    void firstTimeGivesAStartingTip() {
        ProgressionHint hint = advisor.advise(pecDeck, List.of(), WeightUnit.LB);

        assertThat(hint.suggestedWeightKg()).isNull();
        assertThat(hint.suggestedReps()).isEqualTo(15);
        assertThat(hint.message()).contains("First time");
    }

    @Test
    void hittingTopOfRangeOnEverySetAddsFivePoundsForUpperBody() {
        List<SetResult> last = List.of(new SetResult(15, lb(70)), new SetResult(15, lb(70)), new SetResult(15, lb(70)));

        ProgressionHint hint = advisor.advise(pecDeck, last, WeightUnit.LB);

        assertThat(WeightUnit.LB.fromKg(hint.suggestedWeightKg())).isCloseTo(75.0, within(0.01));
        assertThat(hint.suggestedReps()).isEqualTo(12);
        assertThat(hint.message()).contains("75 lb");
    }

    @Test
    void lowerBodyJumpsTenPounds() {
        List<SetResult> last = List.of(new SetResult(12, lb(180)), new SetResult(12, lb(180)), new SetResult(12, lb(180)));

        ProgressionHint hint = advisor.advise(legPress, last, WeightUnit.LB);

        assertThat(WeightUnit.LB.fromKg(hint.suggestedWeightKg())).isCloseTo(190.0, within(0.01));
    }

    @Test
    void usesKilogramStepsForKilogramUsers() {
        List<SetResult> last = List.of(new SetResult(15, 30.0), new SetResult(15, 30.0));

        ProgressionHint hint = advisor.advise(pecDeck, last, WeightUnit.KG);

        assertThat(hint.suggestedWeightKg()).isCloseTo(32.5, within(0.01));
        assertThat(hint.message()).contains("32.5 kg");
    }

    @Test
    void missingRepsKeepsTheWeightAndAsksForOneMoreRep() {
        List<SetResult> last = List.of(new SetResult(15, lb(70)), new SetResult(13, lb(70)), new SetResult(12, lb(70)));

        ProgressionHint hint = advisor.advise(pecDeck, last, WeightUnit.LB);

        assertThat(WeightUnit.LB.fromKg(hint.suggestedWeightKg())).isCloseTo(70.0, within(0.01));
        assertThat(hint.suggestedReps()).isEqualTo(13); // weakest set (12) + 1
        assertThat(hint.message()).contains("same weight");
    }

    @Test
    void usesTheHeaviestWeightFromLastTime() {
        List<SetResult> last = List.of(new SetResult(15, lb(60)), new SetResult(15, lb(70)), new SetResult(15, lb(70)));

        ProgressionHint hint = advisor.advise(pecDeck, last, WeightUnit.LB);

        // Not every set at 70 hit 15? They did, so step up from 70.
        assertThat(WeightUnit.LB.fromKg(hint.suggestedWeightKg())).isCloseTo(75.0, within(0.01));
    }

    @Test
    void timedExercisesGetNoWeightSuggestion() {
        ProgressionHint hint = advisor.advise(plank, List.of(new SetResult(0, null)), WeightUnit.LB);

        assertThat(hint.suggestedWeightKg()).isNull();
        assertThat(hint.message()).isNotBlank();
    }
}
