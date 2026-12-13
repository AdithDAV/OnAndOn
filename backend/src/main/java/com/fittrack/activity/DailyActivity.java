package com.fittrack.activity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;

import java.time.LocalDate;

/**
 * Numbers copied from the Apple Watch (or any tracker) for one day, plus an optional
 * morning weigh-in. One row per date.
 */
@Entity
public class DailyActivity {

    @Id
    private LocalDate date;

    /** Total calories burned (Apple Watch "Total": resting + active). */
    @Min(0)
    private Integer totalBurned;

    /** Active calories (Apple Watch "Move" ring). */
    @Min(0)
    private Integer activeCalories;

    @Min(0)
    private Integer steps;

    private Double weightKg;

    public DailyActivity() {
    }

    public DailyActivity(LocalDate date, Integer totalBurned, Integer activeCalories) {
        this.date = date;
        this.totalBurned = totalBurned;
        this.activeCalories = activeCalories;
    }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public Integer getTotalBurned() { return totalBurned; }
    public void setTotalBurned(Integer totalBurned) { this.totalBurned = totalBurned; }
    public Integer getActiveCalories() { return activeCalories; }
    public void setActiveCalories(Integer activeCalories) { this.activeCalories = activeCalories; }
    public Integer getSteps() { return steps; }
    public void setSteps(Integer steps) { this.steps = steps; }
    public Double getWeightKg() { return weightKg; }
    public void setWeightKg(Double weightKg) { this.weightKg = weightKg; }
}
