package com.fittrack.workout;

import com.fittrack.exercise.SplitDay;

import java.time.LocalDate;

public record StartSessionRequest(LocalDate date, SplitDay splitDay, String notes) {
}
