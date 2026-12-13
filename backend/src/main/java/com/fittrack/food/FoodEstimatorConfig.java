package com.fittrack.food;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FoodEstimatorConfig {

    @Bean
    @ConditionalOnMissingBean(FoodEstimator.class)
    public FoodEstimator notConfiguredFoodEstimator() {
        return new NotConfiguredFoodEstimator();
    }
}
