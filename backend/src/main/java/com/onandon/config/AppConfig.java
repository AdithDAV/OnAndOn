package com.onandon.config;

import com.onandon.nutrition.DisabledPhotoAnalyzer;
import com.onandon.nutrition.FoodDatabase;
import com.onandon.nutrition.IngredientParser;
import com.onandon.nutrition.NutritionEstimator;
import com.onandon.nutrition.PhotoAnalyzer;
import com.onandon.workout.ExerciseCatalog;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public FoodDatabase foodDatabase() {
        return FoodDatabase.fromClasspath("data/foods.json");
    }

    @Bean
    public NutritionEstimator nutritionEstimator(FoodDatabase db, IngredientParser parser) {
        return new NutritionEstimator(db, parser);
    }

    @Bean
    public ExerciseCatalog exerciseCatalog() {
        return ExerciseCatalog.fromClasspath("data/exercises.json");
    }

    @Bean
    @ConditionalOnMissingBean
    public PhotoAnalyzer photoAnalyzer() {
        return new DisabledPhotoAnalyzer();
    }
}
