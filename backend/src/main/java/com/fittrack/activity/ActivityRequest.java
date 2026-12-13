package com.fittrack.activity;

import jakarta.validation.constraints.Min;

/** Watch numbers for a day. Weight is in the profile unit (lb or kg). */
public record ActivityRequest(
        @Min(0) Integer totalBurned,
        @Min(0) Integer activeCalories,
        @Min(0) Integer steps,
        @Min(0) Double weight
) {
}
