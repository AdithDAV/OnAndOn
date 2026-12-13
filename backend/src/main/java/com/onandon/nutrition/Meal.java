package com.onandon.nutrition;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OrderColumn;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Meal {
    @Id
    @GeneratedValue
    private Long id;
    private LocalDate date;
    private String name;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "meal_item")
    @OrderColumn
    private List<MealItem> items = new ArrayList<>();

    protected Meal() {
    }

    public Meal(LocalDate date, String name, List<MealItem> items) {
        this.date = date;
        this.name = name;
        this.items = new ArrayList<>(items);
    }

    public void replace(String name, List<MealItem> items) {
        this.name = name;
        this.items.clear();
        this.items.addAll(items);
    }

    public Long getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getName() {
        return name;
    }

    public List<MealItem> getItems() {
        return items;
    }

    public int getCalories() {
        return items.stream().mapToInt(MealItem::calories).sum();
    }
}
