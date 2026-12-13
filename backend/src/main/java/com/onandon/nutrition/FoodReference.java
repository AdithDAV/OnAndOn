package com.onandon.nutrition;

import java.util.List;

/** Nutrition per 100 g. kcalMin/kcalMax differ for foods that vary a lot (pizza, curry...). */
public record FoodReference(String name, List<String> aliases, double kcalMin, double kcalMax,
                            double protein, double carbs, double fat, double fiber, double addedSugar,
                            Double unitGrams) {

    public FoodReference {
        aliases = aliases == null ? List.of() : List.copyOf(aliases);
    }

    public boolean uncertain() {
        return kcalMax > kcalMin;
    }
}
