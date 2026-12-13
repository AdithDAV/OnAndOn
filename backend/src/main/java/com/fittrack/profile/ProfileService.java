package com.fittrack.profile;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private final ProfileRepository repository;

    public ProfileService(ProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Profile get() {
        return repository.findById(Profile.SINGLETON_ID)
                .orElseGet(() -> repository.save(Profile.defaults()));
    }

    @Transactional
    public Profile update(Profile changes) {
        if (changes.getActiveBurnFactor() < 0 || changes.getActiveBurnFactor() > 1) {
            throw new IllegalArgumentException("activeBurnFactor must be between 0 and 1");
        }
        if (changes.getDailyCalorieTarget() < 800 || changes.getDailyCalorieTarget() > 6000) {
            throw new IllegalArgumentException("dailyCalorieTarget must be between 800 and 6000");
        }
        changes.setId(Profile.SINGLETON_ID);
        if (changes.getWeightUnit() == null) {
            changes.setWeightUnit(WeightUnit.LB);
        }
        return repository.save(changes);
    }
}
