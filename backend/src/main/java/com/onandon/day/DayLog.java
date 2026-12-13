package com.onandon.day;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.LocalDate;

@Entity
public class DayLog {
    @Id
    private LocalDate date;
    private int totalBurn;
    private int activeBurn;

    protected DayLog() {
    }

    public DayLog(LocalDate date, int totalBurn, int activeBurn) {
        this.date = date;
        this.totalBurn = totalBurn;
        this.activeBurn = activeBurn;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getTotalBurn() {
        return totalBurn;
    }

    public int getActiveBurn() {
        return activeBurn;
    }
}
