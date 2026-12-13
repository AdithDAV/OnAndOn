package com.onandon.seed;

import com.onandon.day.DayLog;
import com.onandon.day.DayLogRepository;
import com.onandon.nutrition.Meal;
import com.onandon.nutrition.MealRepository;
import com.onandon.nutrition.NutritionEstimator;
import com.onandon.workout.ExerciseCatalog;
import com.onandon.workout.WorkoutRepository;
import com.onandon.workout.WorkoutSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Loads the sample days from resources/seed into an empty database (dev profile). */
@Component
@ConditionalOnProperty(name = "onandon.seed", havingValue = "true")
public class SeedLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedLoader.class);

    private final MealRepository meals;
    private final DayLogRepository days;
    private final WorkoutRepository workouts;
    private final NutritionEstimator estimator;
    private final ExerciseCatalog catalog;

    public SeedLoader(MealRepository meals, DayLogRepository days, WorkoutRepository workouts,
                      NutritionEstimator estimator, ExerciseCatalog catalog) {
        this.meals = meals;
        this.days = days;
        this.workouts = workouts;
        this.estimator = estimator;
        this.catalog = catalog;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (meals.count() > 0 || workouts.count() > 0) {
            return;
        }
        LocalDate today = LocalDate.now();
        for (Scenario s : ScenarioLoader.load("classpath:seed/*.json")) {
            LocalDate date = today.plusDays(s.dayOffset());
            s.meals().forEach(m -> meals.save(new Meal(date, m.name(), estimator.estimate(m.ingredients()))));
            if (s.burn() != null) {
                days.save(new DayLog(date, s.burn().totalBurn(), s.burn().activeBurn()));
            }
            if (s.workout() != null) {
                WorkoutSession session = new WorkoutSession(date, s.workout().split());
                s.workout().sets().forEach(set -> session.addSet(catalog.byId(set.exerciseId()).orElseThrow(),
                        set.reps(), set.weight(), set.unit()));
                workouts.save(session);
            }
            log.info("Seeded sample day '{}' on {}", s.name(), date);
        }
    }
}
