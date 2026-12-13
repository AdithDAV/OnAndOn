package com.onandon.nutrition;

/** One line of an ingredient list. Exactly one of grams, count or manualCalories is usually set. */
public record ParsedIngredient(String name, Double grams, Double count, Double manualCalories) {
}
