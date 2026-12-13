package com.onandon.workout;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class ExerciseCatalog {

    private final List<Exercise> exercises;

    public ExerciseCatalog(List<Exercise> exercises) {
        this.exercises = List.copyOf(exercises);
    }

    public static ExerciseCatalog fromClasspath(String path) {
        try (InputStream in = new ClassPathResource(path).getInputStream()) {
            return new ExerciseCatalog(new ObjectMapper().readValue(in, new TypeReference<List<Exercise>>() {
            }));
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load " + path, e);
        }
    }

    public List<Exercise> all() {
        return exercises;
    }

    public Optional<Exercise> byId(String id) {
        return exercises.stream().filter(e -> e.id().equals(id)).findFirst();
    }

    public List<Exercise> byRegion(Split split, String region) {
        return exercises.stream().filter(e -> e.split() == split && e.region().equals(region)).toList();
    }

    public List<Suggestion> suggest(Split split, Set<Equipment> available) {
        List<Suggestion> plan = new ArrayList<>();
        for (String region : split.regions()) {
            List<Exercise> options = byRegion(split, region).stream()
                    .filter(e -> available.contains(e.equipment()))
                    .toList();
            if (!options.isEmpty()) {
                plan.add(new Suggestion(region, split.groupOf(region), options.getFirst(),
                        options.subList(1, options.size())));
            }
        }
        return plan;
    }
}
