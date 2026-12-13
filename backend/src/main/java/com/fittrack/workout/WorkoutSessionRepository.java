package com.fittrack.workout;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession, Long> {
    List<WorkoutSession> findByDateBetweenOrderByDateDescIdDesc(LocalDate from, LocalDate to);

    long countByDate(LocalDate date);

    Optional<WorkoutSession> findFirstBySplitDayNotNullOrderByDateDescIdDesc();
}
