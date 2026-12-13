package com.onandon.nutrition;

import java.util.List;
import java.util.Optional;

public class NutritionEstimator {

    private static final double DEFAULT_PORTION_GRAMS = 100;

    private final FoodDatabase db;
    private final IngredientParser parser;

    public NutritionEstimator(FoodDatabase db, IngredientParser parser) {
        this.db = db;
        this.parser = parser;
    }

    public List<MealItem> estimate(String ingredientText) {
        return parser.parse(ingredientText).stream().map(this::estimate).toList();
    }

    public MealItem estimate(ParsedIngredient p) {
        if (p.manualCalories() != null) {
            return new MealItem(p.name(), p.grams(), (int) Math.round(p.manualCalories()), 0, 0, 0, 0, 0, true, true);
        }
        Optional<FoodReference> match = db.find(p.name());
        if (match.isEmpty()) {
            return new MealItem(p.name(), p.grams(), 0, 0, 0, 0, 0, 0, true, false);
        }
        FoodReference f = match.get();
        boolean guessedWeight = false;
        double grams;
        if (p.grams() != null) {
            grams = p.grams();
        } else if (p.count() != null) {
            guessedWeight = f.unitGrams() == null;
            grams = p.count() * (f.unitGrams() == null ? DEFAULT_PORTION_GRAMS : f.unitGrams());
        } else {
            guessedWeight = true;
            grams = f.unitGrams() == null ? DEFAULT_PORTION_GRAMS : f.unitGrams();
        }
        double k = grams / 100.0;
        return new MealItem(p.name(), grams,
                (int) Math.round(CalorieRange.single(f.kcalMin(), f.kcalMax()) * k),
                round1(f.protein() * k), round1(f.carbs() * k), round1(f.fat() * k),
                round1(f.fiber() * k), round1(f.addedSugar() * k),
                f.uncertain() || guessedWeight, true);
    }

    private static double round1(double v) {
        return Math.round(v * 10) / 10.0;
    }
}
