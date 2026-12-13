package com.onandon.workout;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OrderColumn;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class WorkoutSession {

    @Id
    @GeneratedValue
    private Long id;

    private LocalDate date;

    @Enumerated(EnumType.STRING)
    private Split split;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "logged_set")
    @OrderColumn
    private List<LoggedSet> sets = new ArrayList<>();

    protected WorkoutSession() {
    }

    public WorkoutSession(LocalDate date, Split split) {
        this.date = date;
        this.split = split;
    }

    public LoggedSet addSet(Exercise exercise, int reps, double weight, String unit) {
        int setNumber = (int) sets.stream().filter(s -> s.exerciseId().equals(exercise.id())).count() + 1;
        LoggedSet set = new LoggedSet(exercise.id(), exercise.name(), setNumber, reps, weight, unit);
        sets.add(set);
        return set;
    }

    public void removeSet(int index) {
        sets.remove(index);
    }

    public Long getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public Split getSplit() {
        return split;
    }

    public List<LoggedSet> getSets() {
        return sets;
    }
}
