package com.fittrack.workout;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/** Weight is sent in the user's unit (lb or kg) and stored in kg. */
public record LogSetRequest(
        @NotBlank String exerciseId,
        @Min(0) @Max(200) int reps,
        @Min(0) Double weight,
        @Min(0) Integer durationSec
) {
}
