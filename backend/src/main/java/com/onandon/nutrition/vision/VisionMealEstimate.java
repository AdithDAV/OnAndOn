package com.onandon.nutrition.vision;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.util.List;

/** The JSON shape the model is asked to return. The schema sent to the API is generated from this record. */
public record VisionMealEstimate(
        @JsonPropertyDescription("Short name for the meal, e.g. 'Cava bowl' or 'Protein shake'")
        String mealName,
        @JsonPropertyDescription("One entry per ingredient or component you can see or were told about")
        List<Item> items,
        @JsonPropertyDescription("Assumptions worth checking, in one or two short sentences; empty if none")
        String notes
) {
    public record Item(
            @JsonPropertyDescription("Ingredient name, with brand if known")
            String name,
            @JsonPropertyDescription("Estimated weight in grams")
            Double grams,
            @JsonPropertyDescription("Calories (kcal) as one number; when unsure, the higher estimate")
            double calories,
            double protein,
            double carbs,
            double fat,
            double fiber,
            @JsonPropertyDescription("Added sugar in grams, not the natural sugar in fruit or milk")
            double addedSugar
    ) {
    }
}
