package com.fittrack.summary;

import com.fittrack.activity.DailyActivityRepository;
import com.fittrack.food.FoodService;
import com.fittrack.profile.Profile;
import com.fittrack.profile.ProfileService;
import com.fittrack.workout.WorkoutService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class SummaryService {

    private final FoodService food;
    private final DailyActivityRepository activity;
    private final WorkoutService workouts;
    private final ProfileService profiles;
    private final SummaryCalculator calculator;

    public SummaryService(FoodService food, DailyActivityRepository activity, WorkoutService workouts,
                          ProfileService profiles, SummaryCalculator calculator) {
        this.food = food;
        this.activity = activity;
        this.workouts = workouts;
        this.profiles = profiles;
        this.calculator = calculator;
    }

    @Transactional
    public DailySummary forDate(LocalDate date) {
        return forDate(date, profiles.get());
    }

    @Transactional
    public List<DailySummary> range(LocalDate from, LocalDate to) {
        if (to.isBefore(from)) {
            throw new IllegalArgumentException("'to' must not be before 'from'");
        }
        if (from.plusDays(366).isBefore(to)) {
            throw new IllegalArgumentException("Ask for at most a year at a time");
        }
        Profile profile = profiles.get();
        List<DailySummary> result = new ArrayList<>();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            result.add(forDate(d, profile));
        }
        return result;
    }

    private DailySummary forDate(LocalDate date, Profile profile) {
        return calculator.calculate(date, food.forDate(date), activity.findById(date).orElse(null), profile,
                (int) workouts.countOn(date));
    }
}
