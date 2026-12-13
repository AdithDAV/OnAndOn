package com.fittrack.food;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.validation.Valid;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class FoodEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private LocalDate date;

    @NotNull
    @Enumerated(EnumType.STRING)
    private MealType mealType;

    @NotBlank
    private String name;

    @Min(0)
    @Max(10000)
    private int calories;

    @Min(0)
    private double proteinG;
    @Min(0)
    private double fiberG;
    @Min(0)
    private double carbsG;
    @Min(0)
    private double fatG;

    @Min(0)
    private double addedSugarG;

    /** Per-item breakdown. When present, the meal totals are the sum of the items. */
    @Valid
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "food_item", joinColumns = @JoinColumn(name = "food_entry_id"))
    @OrderColumn(name = "position")
    private List<FoodItem> items = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private FoodSource source = FoodSource.MANUAL;

    private String notes;

    @JsonCreator
    public FoodEntry() {
    }

    public FoodEntry(LocalDate date, MealType mealType, String name, int calories, double proteinG, double fiberG) {
        this.date = date;
        this.mealType = mealType;
        this.name = name;
        this.calories = calories;
        this.proteinG = proteinG;
        this.fiberG = fiberG;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public MealType getMealType() { return mealType; }
    public void setMealType(MealType mealType) { this.mealType = mealType; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getCalories() { return calories; }
    public void setCalories(int calories) { this.calories = calories; }
    public double getProteinG() { return proteinG; }
    public void setProteinG(double proteinG) { this.proteinG = proteinG; }
    public double getFiberG() { return fiberG; }
    public void setFiberG(double fiberG) { this.fiberG = fiberG; }
    public double getCarbsG() { return carbsG; }
    public void setCarbsG(double carbsG) { this.carbsG = carbsG; }
    public double getFatG() { return fatG; }
    public void setFatG(double fatG) { this.fatG = fatG; }
    public double getAddedSugarG() { return addedSugarG; }
    public void setAddedSugarG(double addedSugarG) { this.addedSugarG = addedSugarG; }
    public List<FoodItem> getItems() { return items; }
    public void setItems(List<FoodItem> items) { this.items = items == null ? new ArrayList<>() : new ArrayList<>(items); }

    /** Replace the meal totals with the sum of its items (no-op for a quick entry without items). */
    public void recalculateFromItems() {
        if (items.isEmpty()) {
            return;
        }
        calories = items.stream().mapToInt(FoodItem::getCalories).sum();
        proteinG = round1(items.stream().mapToDouble(FoodItem::getProteinG).sum());
        carbsG = round1(items.stream().mapToDouble(FoodItem::getCarbsG).sum());
        fatG = round1(items.stream().mapToDouble(FoodItem::getFatG).sum());
        fiberG = round1(items.stream().mapToDouble(FoodItem::getFiberG).sum());
        addedSugarG = round1(items.stream().mapToDouble(FoodItem::getAddedSugarG).sum());
    }

    private static double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }

    public FoodSource getSource() { return source; }
    public void setSource(FoodSource source) { this.source = source; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
