package com.fittrack.food;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface FoodEntryRepository extends JpaRepository<FoodEntry, Long> {
    List<FoodEntry> findByDateOrderByIdAsc(LocalDate date);

    List<FoodEntry> findByDateBetween(LocalDate from, LocalDate to);
}
