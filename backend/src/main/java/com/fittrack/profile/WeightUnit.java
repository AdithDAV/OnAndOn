package com.fittrack.profile;

public enum WeightUnit {
    KG(1.0),
    LB(0.45359237);

    private final double kgPerUnit;

    WeightUnit(double kgPerUnit) {
        this.kgPerUnit = kgPerUnit;
    }

    public double toKg(double value) {
        return value * kgPerUnit;
    }

    public double fromKg(double kg) {
        return kg / kgPerUnit;
    }
}
