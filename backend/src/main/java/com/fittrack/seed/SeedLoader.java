package com.fittrack.seed;

import com.fittrack.activity.ActivityService;
import com.fittrack.food.FoodEntryRepository;
import com.fittrack.food.FoodService;
import com.fittrack.profile.ProfileService;
import com.fittrack.workout.LogSetRequest;
import com.fittrack.workout.StartSessionRequest;
import com.fittrack.workout.WorkoutService;
import com.fittrack.workout.WorkoutSession;
import com.fittrack.workout.WorkoutSessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

/** Loads a seed file (the sample week, or your own personal-seed.json) into an empty database. */
@Component
public class SeedLoader {

    private static final Logger log = LoggerFactory.getLogger(SeedLoader.class);

    private final ProfileService profiles;
    private final FoodService food;
    private final FoodEntryRepository foodRepository;
    private final ActivityService activity;
    private final WorkoutService workouts;
    private final WorkoutSessionRepository sessionRepository;
    private final JsonMapper mapper = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .build();

    public SeedLoader(ProfileService profiles, FoodService food, FoodEntryRepository foodRepository,
                      ActivityService activity, WorkoutService workouts, WorkoutSessionRepository sessionRepository) {
        this.profiles = profiles;
        this.food = food;
        this.foodRepository = foodRepository;
        this.activity = activity;
        this.workouts = workouts;
        this.sessionRepository = sessionRepository;
    }

    /** Returns false, and changes nothing, when any meal or workout is already saved. */
    @Transactional
    public boolean loadIfEmpty(Resource resource) {
        if (foodRepository.count() > 0 || sessionRepository.count() > 0) {
            log.info("Skipping seed {}: the database already has data", resource.getDescription());
            return false;
        }
        SeedData data = read(resource);
        if (data.profile() != null) {
            profiles.update(data.profile());
        }
        if (data.food() != null) {
            data.food().forEach(food::create);
        }
        if (data.activity() != null) {
            data.activity().forEach(a -> activity.save(a.date(), a.toRequest()));
        }
        if (data.workouts() != null) {
            for (SeedData.SeedWorkout w : data.workouts()) {
                WorkoutSession session = workouts.start(new StartSessionRequest(w.date(), w.splitDay(), w.notes()));
                w.sets().forEach(s -> workouts.logSet(session.getId(),
                        new LogSetRequest(s.exerciseId(), s.reps(), s.weight(), s.durationSec())));
                workouts.finish(session.getId());
            }
        }
        log.info("Loaded seed {}", resource.getDescription());
        return true;
    }

    private SeedData read(Resource resource) {
        try (InputStream in = resource.getInputStream()) {
            return mapper.readValue(in, SeedData.class);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read seed " + resource.getDescription(), e);
        }
    }
}
