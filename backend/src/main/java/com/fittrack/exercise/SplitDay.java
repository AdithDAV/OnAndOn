package com.fittrack.exercise;

import java.util.List;

/** The body-part split: chest + biceps, back + triceps, legs, shoulders. */
public enum SplitDay {
    CHEST_BICEPS("Chest + Biceps", List.of(Muscle.CHEST, Muscle.BICEPS)),
    BACK_TRICEPS("Back + Triceps", List.of(Muscle.BACK, Muscle.TRICEPS)),
    LEGS("Legs", List.of(Muscle.LEGS)),
    SHOULDERS("Shoulders", List.of(Muscle.SHOULDERS)),
    CARDIO_CORE("Cardio + Core", List.of(Muscle.CARDIO, Muscle.CORE));

    private static final List<SplitDay> ROTATION = List.of(CHEST_BICEPS, BACK_TRICEPS, LEGS, SHOULDERS);

    private final String label;
    private final List<Muscle> muscles;

    SplitDay(String label, List<Muscle> muscles) {
        this.label = label;
        this.muscles = muscles;
    }

    public String label() {
        return label;
    }

    public List<Muscle> muscles() {
        return muscles;
    }

    /** The split day that follows the last one trained. Cardio days do not move the rotation. */
    public static SplitDay next(SplitDay last) {
        int index = last == null ? -1 : ROTATION.indexOf(last);
        return index < 0 ? ROTATION.getFirst() : ROTATION.get((index + 1) % ROTATION.size());
    }
}
