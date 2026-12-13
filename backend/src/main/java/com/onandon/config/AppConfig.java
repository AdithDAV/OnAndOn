package com.onandon.config;

import com.onandon.nutrition.DisabledPhotoAnalyzer;
import com.onandon.nutrition.claude.AnthropicClaudeGateway;
import com.onandon.nutrition.claude.ClaudePhotoAnalyzer;
import com.onandon.nutrition.FoodDatabase;
import com.onandon.nutrition.IngredientParser;
import com.onandon.nutrition.NutritionEstimator;
import com.onandon.nutrition.PhotoAnalyzer;
import com.onandon.workout.ExerciseCatalog;
import org.springframework.beans.factory.annotation.Value;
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

    /** Claude photo estimates when ANTHROPIC_API_KEY is set; otherwise the photo button asks you to type the meal. */
    @Bean
    @ConditionalOnMissingBean
    public PhotoAnalyzer photoAnalyzer(@Value("${onandon.anthropic.api-key:}") String apiKey,
                                       @Value("${onandon.anthropic.model:claude-opus-5-5}") String model) {
        if (apiKey.isBlank()) {
            return new DisabledPhotoAnalyzer();
        }
        return new ClaudePhotoAnalyzer(new AnthropicClaudeGateway(apiKey, model));
    }
}
