package com.fittrack.exercise;

import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SuggestionServiceTest {

    private final ExerciseCatalog catalog = ExerciseCatalog.fromClasspath();
    private final SuggestionService service = new SuggestionService(catalog);
    private final EnumSet<Equipment> everything = EnumSet.allOf(Equipment.class);

    @Test
    void rotatesThroughTheBodyPartSplit() {
        assertThat(SplitDay.next(null)).isEqualTo(SplitDay.CHEST_BICEPS);
        assertThat(SplitDay.next(SplitDay.CHEST_BICEPS)).isEqualTo(SplitDay.BACK_TRICEPS);
        assertThat(SplitDay.next(SplitDay.BACK_TRICEPS)).isEqualTo(SplitDay.LEGS);
        assertThat(SplitDay.next(SplitDay.LEGS)).isEqualTo(SplitDay.SHOULDERS);
        assertThat(SplitDay.next(SplitDay.SHOULDERS)).isEqualTo(SplitDay.CHEST_BICEPS);
        assertThat(SplitDay.next(SplitDay.CARDIO_CORE)).isEqualTo(SplitDay.CHEST_BICEPS);
    }

    @Test
    void chestDayHitsEveryChestAndBicepsRegion() {
        List<Exercise> plan = service.plan(SplitDay.CHEST_BICEPS, everything).exercises();

        assertThat(plan).extracting(Exercise::region)
                .contains("Upper chest", "Middle chest", "Lower chest", "Long head", "Short head", "Brachialis");
        assertThat(plan).allMatch(e -> e.muscle() == Muscle.CHEST || e.muscle() == Muscle.BICEPS);
    }

    @Test
    void chestComesBeforeBicepsSoBigMusclesGoFirst() {
        List<Exercise> plan = service.plan(SplitDay.CHEST_BICEPS, everything).exercises();

        int lastChest = -1;
        int firstBiceps = Integer.MAX_VALUE;
        for (int i = 0; i < plan.size(); i++) {
            if (plan.get(i).muscle() == Muscle.CHEST) lastChest = i;
            if (plan.get(i).muscle() == Muscle.BICEPS) firstBiceps = Math.min(firstBiceps, i);
        }
        assertThat(lastChest).isLessThan(firstBiceps);
    }

    @Test
    void cableOnlyGymStillCoversChestWithCables() {
        WorkoutPlan plan = service.plan(SplitDay.CHEST_BICEPS, EnumSet.of(Equipment.CABLE));

        assertThat(plan.exercises()).isNotEmpty().allMatch(e -> e.equipment() == Equipment.CABLE);
        assertThat(plan.exercises()).extracting(Exercise::region)
                .contains("Upper chest", "Middle chest", "Lower chest");
    }

    @Test
    void reportsRegionsThatCannotBeTrainedWithTheEquipment() {
        WorkoutPlan plan = service.plan(SplitDay.SHOULDERS, EnumSet.of(Equipment.BODYWEIGHT));

        assertThat(plan.missingRegions()).contains("Side delts", "Rear delts");
    }

    @Test
    void alternativesTrainTheSameRegionWithOtherKit() {
        List<Exercise> alternatives = service.alternatives("pec-deck", EnumSet.of(Equipment.CABLE, Equipment.DUMBBELL));

        assertThat(alternatives).isNotEmpty()
                .allMatch(e -> e.region().equals("Middle chest"))
                .noneMatch(e -> e.id().equals("pec-deck"))
                .allMatch(e -> e.equipment() == Equipment.CABLE || e.equipment() == Equipment.DUMBBELL);
    }

    @Test
    void emptyEquipmentMeansEverything() {
        WorkoutPlan plan = service.plan(SplitDay.LEGS, EnumSet.noneOf(Equipment.class));

        assertThat(plan.exercises()).extracting(Exercise::region)
                .contains("Quads", "Hamstrings", "Glutes", "Calves");
    }
}
