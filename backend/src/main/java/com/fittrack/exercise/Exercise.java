package com.fittrack.exercise;

import java.util.List;

/**
 * One exercise from shared/exercises.json.
 *
 * @param region     the part of the muscle it targets, e.g. "Upper chest" or "Rear delts"
 * @param machine    the machine or setup name you would look for in the gym
 * @param feel       where you should feel it
 * @param wrongPlace what to change if you feel it somewhere else
 */
public record Exercise(
        String id,
        String name,
        Muscle muscle,
        String region,
        Equipment equipment,
        String machine,
        ExerciseType type,
        int sets,
        int repsLow,
        int repsHigh,
        Integer durationSec,
        int restSec,
        boolean lowerBody,
        String feel,
        List<String> cues,
        String wrongPlace
) {
    public Exercise {
        cues = cues == null ? List.of() : List.copyOf(cues);
    }
}
