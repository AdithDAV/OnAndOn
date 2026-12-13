package com.fittrack.activity;

import com.fittrack.profile.ProfileService;
import com.fittrack.profile.WeightUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ActivityService {

    private final DailyActivityRepository repository;
    private final ProfileService profiles;

    public ActivityService(DailyActivityRepository repository, ProfileService profiles) {
        this.repository = repository;
        this.profiles = profiles;
    }

    @Transactional(readOnly = true)
    public List<DailyActivity> range(LocalDate from, LocalDate to) {
        return repository.findByDateBetweenOrderByDateAsc(from, to);
    }

    @Transactional(readOnly = true)
    public DailyActivity get(LocalDate date) {
        return repository.findById(date).orElseGet(() -> new DailyActivity(date, null, null));
    }

    /** Only the fields you send are changed, so the weigh-in and the watch numbers can be logged separately. */
    @Transactional
    public DailyActivity save(LocalDate date, ActivityRequest request) {
        DailyActivity activity = repository.findById(date).orElseGet(() -> new DailyActivity(date, null, null));
        if (request.totalBurned() != null) activity.setTotalBurned(request.totalBurned());
        if (request.activeCalories() != null) activity.setActiveCalories(request.activeCalories());
        if (request.steps() != null) activity.setSteps(request.steps());
        if (request.weight() != null) {
            WeightUnit unit = profiles.get().getWeightUnit();
            activity.setWeightKg(Math.round(unit.toKg(request.weight()) * 100.0) / 100.0);
        }
        return repository.save(activity);
    }
}
