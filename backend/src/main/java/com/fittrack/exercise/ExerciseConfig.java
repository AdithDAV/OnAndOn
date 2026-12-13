package com.fittrack.exercise;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ExerciseConfig {

    @Bean
    public ExerciseCatalog exerciseCatalog() {
        return ExerciseCatalog.fromClasspath();
    }

    @Bean
    public SuggestionService suggestionService(ExerciseCatalog catalog) {
        return new SuggestionService(catalog);
    }

    @Bean
    public ProgressionAdvisor progressionAdvisor() {
        return new ProgressionAdvisor();
    }
}
