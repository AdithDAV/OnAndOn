package com.fittrack.activity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface DailyActivityRepository extends JpaRepository<DailyActivity, LocalDate> {
    List<DailyActivity> findByDateBetweenOrderByDateAsc(LocalDate from, LocalDate to);
}
