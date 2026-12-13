package com.fittrack.exercise;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

/** The exercise library, loaded from exercises.json (shared with the React app). */
public class ExerciseCatalog {

    private final List<Exercise> exercises;

    public ExerciseCatalog(List<Exercise> exercises) {
        this.exercises = List.copyOf(exercises);
    }

    public static ExerciseCatalog fromClasspath() {
        JsonMapper mapper = JsonMapper.builder()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
        try (InputStream in = ExerciseCatalog.class.getResourceAsStream("/exercises.json")) {
            if (in == null) {
                throw new IllegalStateException("exercises.json is missing from the classpath");
            }
            return new ExerciseCatalog(mapper.readValue(in, new TypeReference<List<Exercise>>() {
            }));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public List<Exercise> all() {
        return exercises;
    }

    public Optional<Exercise> findById(String id) {
        return exercises.stream().filter(e -> e.id().equals(id)).findFirst();
    }

    public List<Exercise> byMuscle(Muscle muscle) {
        return exercises.stream().filter(e -> e.muscle() == muscle).toList();
    }

    /** Regions of a muscle in the order they first appear in the catalog. */
    public List<String> regionsOf(Muscle muscle) {
        LinkedHashSet<String> regions = new LinkedHashSet<>();
        byMuscle(muscle).forEach(e -> regions.add(e.region()));
        return List.copyOf(regions);
    }
}
