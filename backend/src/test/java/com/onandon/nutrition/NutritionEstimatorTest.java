package com.onandon.nutrition;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class NutritionEstimatorTest {

    private final FoodDatabase db = FoodDatabase.fromClasspath("data/foods.json");
    private final NutritionEstimator estimator = new NutritionEstimator(db, new IngredientParser());

    @Test
    void scalesPer100gValuesByWeight() {
        MealItem item = estimator.estimate("200g chicken breast").getFirst();
        assertThat(item.name()).isEqualTo("chicken breast");
        assertThat(item.grams()).isEqualTo(200.0);
        assertThat(item.calories()).isEqualTo(330); // 165 kcal / 100 g
        assertThat(item.protein()).isEqualTo(62.0);
        assertThat(item.estimated()).isFalse();
    }

    @Test
    void usesTypicalPieceWeightForCounts() {
        MealItem eggs = estimator.estimate("2 eggs").getFirst();
        assertThat(eggs.grams()).isEqualTo(100.0); // 50 g per egg
        assertThat(eggs.calories()).isEqualTo(143);
    }

    @Test
    void usesTheHigherCalorieNumberWhenAFoodHasARange() {
        FoodReference pizza = db.find("pizza").orElseThrow();
        assertThat(pizza.kcalMax()).isGreaterThan(pizza.kcalMin());

        MealItem item = estimator.estimate("100g pizza").getFirst();
        assertThat(item.calories()).isEqualTo((int) Math.round(pizza.kcalMax()));
        assertThat(item.estimated()).isTrue();
    }

    @Test
    void flagsUnknownFoodsForManualEditInsteadOfGuessingZeroSilently() {
        MealItem item = estimator.estimate("100g dragonfruit jam").getFirst();
        assertThat(item.recognized()).isFalse();
        assertThat(item.calories()).isZero();
    }

    @Test
    void manualCalorieLinesKeepTheirNumber() {
        MealItem item = estimator.estimate("protein bar: 200-250 kcal").getFirst();
        assertThat(item.calories()).isEqualTo(250);
        assertThat(item.estimated()).isTrue();
    }

    @Test
    void reportsFiberAndAddedSugar() {
        List<MealItem> items = estimator.estimate("80g oats\n20g honey");
        MealItem oats = items.get(0);
        MealItem honey = items.get(1);
        assertThat(oats.fiber()).isGreaterThan(8.0);
        assertThat(honey.addedSugar()).isGreaterThan(15.0);
        assertThat(oats.addedSugar()).isZero();
    }

    @Test
    void matchesPluralsAndAliases() {
        assertThat(db.find("bananas")).isPresent();
        assertThat(db.find("greek yoghurt")).isPresent();
        assertThat(db.find("chapati")).isPresent();
    }

    @Test
    void singleNumberHelperPicksTheHigherValue() {
        assertThat(CalorieRange.single(300, 400)).isEqualTo(400);
        assertThat(CalorieRange.single(400, 300)).isEqualTo(400);
        assertThat(CalorieRange.single(250, 250)).isEqualTo(250);
    }
}
