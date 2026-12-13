package com.onandon.day;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface DayLogRepository extends JpaRepository<DayLog, LocalDate> {
}
