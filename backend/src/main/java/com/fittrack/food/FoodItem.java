package com.fittrack.food;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/** One ingredient or component of a meal, e.g. "Falafel" in a Cava bowl. */
@Embeddable
public class FoodItem {

    @NotBlank
    private String name;
    @Min(0)
    private Double grams;
    @Min(0)
    private int calories;
    @Min(0)
    private double proteinG;
    @Min(0)
    private double carbsG;
    @Min(0)
    private double fatG;
    @Min(0)
    private double fiberG;
    @Min(0)
    private double addedSugarG;

    @JsonCreator
    public FoodItem() {
    }

    public FoodItem(String name, Double grams, int calories, double proteinG, double carbsG, double fatG,
                    double fiberG, double addedSugarG) {
        this.name = name;
        this.grams = grams;
        this.calories = calories;
        this.proteinG = proteinG;
        this.carbsG = carbsG;
        this.fatG = fatG;
        this.fiberG = fiberG;
        this.addedSugarG = addedSugarG;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Double getGrams() { return grams; }
    public void setGrams(Double grams) { this.grams = grams; }
    public int getCalories() { return calories; }
    public void setCalories(int calories) { this.calories = calories; }
    public double getProteinG() { return proteinG; }
    public void setProteinG(double proteinG) { this.proteinG = proteinG; }
    public double getCarbsG() { return carbsG; }
    public void setCarbsG(double carbsG) { this.carbsG = carbsG; }
    public double getFatG() { return fatG; }
    public void setFatG(double fatG) { this.fatG = fatG; }
    public double getFiberG() { return fiberG; }
    public void setFiberG(double fiberG) { this.fiberG = fiberG; }
    public double getAddedSugarG() { return addedSugarG; }
    public void setAddedSugarG(double addedSugarG) { this.addedSugarG = addedSugarG; }
}
