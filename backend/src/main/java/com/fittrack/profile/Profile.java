package com.fittrack.profile;

import com.fittrack.exercise.Equipment;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * The single user's settings and goals. This app is built for one person, so there is
 * exactly one row with id 1.
 */
@Entity
public class Profile {

    public static final long SINGLETON_ID = 1L;

    @Id
    private Long id = SINGLETON_ID;

    private String name;
    private Integer age;
    private Double heightCm;
    private Double currentWeightKg;
    private Double goalWeightKg;

    @Enumerated(EnumType.STRING)
    private Sex sex;

    @Enumerated(EnumType.STRING)
    private WeightUnit weightUnit = WeightUnit.LB;

    private int dailyCalorieTarget = 1800;
    private int proteinTargetG = 90;
    private int fiberTargetG = 30;
    private int addedSugarLimitG = 25;
    private int stepGoal = 8000;
    private LocalDate goalDate;

    /** Free text such as "no beef, no salads". Shown when logging food and given to the estimator. */
    @Column(length = 500)
    private String dietaryNotes;

    /** What your gym has. Empty means everything. */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "profile_equipment", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "equipment")
    @Enumerated(EnumType.STRING)
    private Set<Equipment> availableEquipment = new HashSet<>();

    /**
     * Share of Apple Watch active calories counted in the adjusted burn. Watches tend to
     * over-count active calories, so 0.8 keeps 80% of them. Resting calories are kept in full.
     */
    private double activeBurnFactor = 0.8;

    public static Profile defaults() {
        return new Profile();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public Double getHeightCm() { return heightCm; }
    public void setHeightCm(Double heightCm) { this.heightCm = heightCm; }
    public Double getCurrentWeightKg() { return currentWeightKg; }
    public void setCurrentWeightKg(Double currentWeightKg) { this.currentWeightKg = currentWeightKg; }
    public Double getGoalWeightKg() { return goalWeightKg; }
    public void setGoalWeightKg(Double goalWeightKg) { this.goalWeightKg = goalWeightKg; }
    public Sex getSex() { return sex; }
    public void setSex(Sex sex) { this.sex = sex; }
    public WeightUnit getWeightUnit() { return weightUnit; }
    public void setWeightUnit(WeightUnit weightUnit) { this.weightUnit = weightUnit; }
    public int getDailyCalorieTarget() { return dailyCalorieTarget; }
    public void setDailyCalorieTarget(int dailyCalorieTarget) { this.dailyCalorieTarget = dailyCalorieTarget; }
    public int getProteinTargetG() { return proteinTargetG; }
    public void setProteinTargetG(int proteinTargetG) { this.proteinTargetG = proteinTargetG; }
    public int getFiberTargetG() { return fiberTargetG; }
    public void setFiberTargetG(int fiberTargetG) { this.fiberTargetG = fiberTargetG; }
    public int getAddedSugarLimitG() { return addedSugarLimitG; }
    public void setAddedSugarLimitG(int addedSugarLimitG) { this.addedSugarLimitG = addedSugarLimitG; }
    public int getStepGoal() { return stepGoal; }
    public void setStepGoal(int stepGoal) { this.stepGoal = stepGoal; }
    public LocalDate getGoalDate() { return goalDate; }
    public void setGoalDate(LocalDate goalDate) { this.goalDate = goalDate; }
    public String getDietaryNotes() { return dietaryNotes; }
    public void setDietaryNotes(String dietaryNotes) { this.dietaryNotes = dietaryNotes; }
    public Set<Equipment> getAvailableEquipment() { return availableEquipment; }
    public void setAvailableEquipment(Set<Equipment> availableEquipment) {
        this.availableEquipment = availableEquipment == null ? new HashSet<>() : new HashSet<>(availableEquipment);
    }
    public double getActiveBurnFactor() { return activeBurnFactor; }
    public void setActiveBurnFactor(double activeBurnFactor) { this.activeBurnFactor = activeBurnFactor; }
}
