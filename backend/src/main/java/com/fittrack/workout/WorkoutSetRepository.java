package com.fittrack.workout;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkoutSetRepository extends JpaRepository<WorkoutSet, Long> {
    /** Every set of an exercise, newest session first. */
    List<WorkoutSet> findByExerciseIdOrderBySessionDateDescSessionIdDescSetNumberAsc(String exerciseId);
}
