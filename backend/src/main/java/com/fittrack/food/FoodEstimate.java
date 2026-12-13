package com.fittrack.food;

import java.util.List;

/** A suggested breakdown. It is never saved until you confirm it in the app. */
public record FoodEstimate(String mealName, List<FoodItem> items, String notes) {

    public int totalCalories() {
        return items.stream().mapToInt(FoodItem::getCalories).sum();
    }
}
