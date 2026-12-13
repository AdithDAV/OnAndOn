package com.onandon.nutrition;

import jakarta.persistence.Embeddable;

/**
 * One editable line of a meal. calories is always a single number (the higher one if the
 * estimate was a range). recognized=false means the food was not found and must be edited.
 */
@Embeddable
public record MealItem(String name, Double grams, int calories, double protein, double carbs, double fat,
                       double fiber, double addedSugar, boolean estimated, boolean recognized) {
}
