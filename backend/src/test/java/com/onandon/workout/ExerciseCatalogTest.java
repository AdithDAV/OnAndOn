package com.onandon.workout;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ExerciseCatalogTest {

    private final ExerciseCatalog catalog = ExerciseCatalog.fromClasspath("data/exercises.json");

    @ParameterizedTest
    @EnumSource(Split.class)
    void everySplitHasExercisesForEachOfItsRegions(Split split) {
        for (String region : split.regions()) {
            assertThat(catalog.byRegion(split, region))
                    .as("%s / %s", split, region)
                    .isNotEmpty();
        }
    }

    @Test
    void everyExerciseHasFormCuesAndWhereToFeelIt() {
        assertThat(catalog.all()).allSatisfy(e -> {
            assertThat(e.cues()).as(e.id()).isNotEmpty();
            assertThat(e.feelIt()).as(e.id()).isNotBlank();
        });
    }

    @Test
    void chestAndBicepsCoversBothMuscles() {
        Set<String> groups = Split.CHEST_BICEPS.muscleGroups();
        assertThat(groups).containsExactlyInAnyOrder("chest", "biceps");
    }

    @Test
    void suggestionsGiveOneExercisePerRegionUsingOnlyAvailableEquipment() {
        List<Suggestion> plan = catalog.suggest(Split.LEGS, EnumSet.of(Equipment.DUMBBELL, Equipment.BODYWEIGHT));
        assertThat(plan).isNotEmpty();
        assertThat(plan).allSatisfy(s -> {
            assertThat(EnumSet.of(Equipment.DUMBBELL, Equipment.BODYWEIGHT)).contains(s.exercise().equipment());
            assertThat(s.alternatives()).allSatisfy(a ->
                    assertThat(EnumSet.of(Equipment.DUMBBELL, Equipment.BODYWEIGHT)).contains(a.equipment()));
        });
        assertThat(plan).extracting(Suggestion::region).doesNotHaveDuplicates();
    }

    @Test
    void suggestionsFollowTheSplitRegionOrder() {
        List<Suggestion> plan = catalog.suggest(Split.CHEST_BICEPS, EnumSet.allOf(Equipment.class));
        assertThat(plan).extracting(Suggestion::region)
                .containsExactlyElementsOf(Split.CHEST_BICEPS.regions());
    }

    @Test
    void regionsWithNoMatchingEquipmentAreSkipped() {
        List<Suggestion> plan = catalog.suggest(Split.BACK_TRICEPS, EnumSet.of(Equipment.SMITH));
        assertThat(plan).allSatisfy(s -> assertThat(s.exercise().equipment()).isEqualTo(Equipment.SMITH));
    }
}
