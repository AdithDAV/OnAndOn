package com.fittrack.food;

/** Turns a photo or ingredient list into an editable per-item breakdown. */
public interface FoodEstimator {

    /** Single-number calories per item; when unsure, the higher estimate. */
    FoodEstimate estimate(FoodEstimateRequest request, String dietaryNotes);
}
