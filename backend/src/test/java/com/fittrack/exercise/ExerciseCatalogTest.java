package com.fittrack.exercise;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ExerciseCatalogTest {

    private final ExerciseCatalog catalog = ExerciseCatalog.fromClasspath();

    @Test
    void loadsTheSharedCatalog() {
        assertThat(catalog.all()).hasSizeGreaterThan(40);
    }

    @Test
    void idsAreUnique() {
        Set<String> ids = new HashSet<>();
        catalog.all().forEach(e -> assertThat(ids.add(e.id())).as("duplicate id " + e.id()).isTrue());
    }

    @Test
    void everyStrengthExerciseHasFormCuesAndWhereToFeelIt() {
        catalog.all().stream().filter(e -> e.type() == ExerciseType.STRENGTH).forEach(e -> {
            assertThat(e.cues()).as(e.id()).isNotEmpty();
            assertThat(e.feel()).as(e.id()).isNotBlank();
            assertThat(e.wrongPlace()).as(e.id()).isNotBlank();
            assertThat(e.repsHigh()).as(e.id()).isGreaterThanOrEqualTo(e.repsLow());
        });
    }

    @Test
    void chestCoversUpperMiddleAndLower() {
        assertThat(catalog.regionsOf(Muscle.CHEST))
                .containsExactly("Upper chest", "Middle chest", "Lower chest");
    }

    @Test
    void shouldersCoverFrontSideAndRearDelts() {
        assertThat(catalog.regionsOf(Muscle.SHOULDERS))
                .contains("Front delts", "Side delts", "Rear delts");
    }

    @Test
    void bicepsCoverLongAndShortHead() {
        assertThat(catalog.regionsOf(Muscle.BICEPS)).contains("Long head", "Short head");
    }

    @Test
    void findsExerciseById() {
        assertThat(catalog.findById("pec-deck")).hasValueSatisfying(e -> {
            assertThat(e.machine()).isEqualTo("Pec deck");
            assertThat(e.muscle()).isEqualTo(Muscle.CHEST);
        });
        assertThat(catalog.findById("does-not-exist")).isEmpty();
    }

    @Test
    void filtersByMuscle() {
        List<Exercise> legs = catalog.byMuscle(Muscle.LEGS);
        assertThat(legs).isNotEmpty().allMatch(e -> e.muscle() == Muscle.LEGS);
    }
}
