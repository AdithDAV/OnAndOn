package com.fittrack.food;

import com.fittrack.common.ServiceUnavailableException;

/** Used until a vision provider is configured. Manual entry still works. */
public class NotConfiguredFoodEstimator implements FoodEstimator {

    @Override
    public FoodEstimate estimate(FoodEstimateRequest request, String dietaryNotes) {
        throw new ServiceUnavailableException(
                "Photo estimates are not set up on the server yet. You can still type the meal in.");
    }
}
