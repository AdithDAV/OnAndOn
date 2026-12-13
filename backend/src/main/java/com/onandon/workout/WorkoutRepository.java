package com.onandon.workout;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface WorkoutRepository extends JpaRepository<WorkoutSession, Long> {
    List<WorkoutSession> findByDateOrderByIdAsc(LocalDate date);

    List<WorkoutSession> findTop20ByOrderByDateDescIdDesc();
}
