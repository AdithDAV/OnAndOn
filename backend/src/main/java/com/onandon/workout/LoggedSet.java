package com.onandon.workout;

import jakarta.persistence.Embeddable;

@Embeddable
public record LoggedSet(String exerciseId, String exerciseName, int setNumber, int reps, double weight, String unit) {
}
