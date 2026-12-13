package com.fittrack.exercise;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Builds a session for a split day: one exercise for every region of each muscle. */
public class SuggestionService {

    private final ExerciseCatalog catalog;

    public SuggestionService(ExerciseCatalog catalog) {
        this.catalog = catalog;
    }

    public WorkoutPlan plan(SplitDay day, Set<Equipment> available) {
        Set<Equipment> kit = available == null || available.isEmpty() ? EnumSet.allOf(Equipment.class) : available;
        List<Exercise> picks = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (Muscle muscle : day.muscles()) {
            for (String region : catalog.regionsOf(muscle)) {
                Optional<Exercise> pick = catalog.byMuscle(muscle).stream()
                        .filter(e -> e.region().equals(region))
                        .filter(e -> kit.contains(e.equipment()))
                        .findFirst();
                pick.ifPresentOrElse(picks::add, () -> missing.add(region));
            }
        }
        return new WorkoutPlan(day, day.label(), List.copyOf(picks), List.copyOf(missing));
    }

    /** Other exercises for the same muscle region that use the equipment you have. */
    public List<Exercise> alternatives(String exerciseId, Set<Equipment> available) {
        Exercise original = catalog.findById(exerciseId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown exercise " + exerciseId));
        Set<Equipment> kit = available == null || available.isEmpty() ? EnumSet.allOf(Equipment.class) : available;
        return catalog.byMuscle(original.muscle()).stream()
                .filter(e -> e.region().equals(original.region()))
                .filter(e -> !e.id().equals(exerciseId))
                .filter(e -> kit.contains(e.equipment()))
                .toList();
    }
}
