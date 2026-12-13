package com.fittrack.exercise;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

public final class EquipmentParser {

    private EquipmentParser() {
    }

    /** "CABLE,DUMBBELL" -> {CABLE, DUMBBELL}. Blank means everything. */
    public static Set<Equipment> parse(String csv) {
        if (csv == null || csv.isBlank()) {
            return EnumSet.allOf(Equipment.class);
        }
        EnumSet<Equipment> result = EnumSet.noneOf(Equipment.class);
        Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .forEach(s -> {
                    try {
                        result.add(Equipment.valueOf(s.toUpperCase()));
                    } catch (IllegalArgumentException e) {
                        throw new IllegalArgumentException("Unknown equipment: " + s);
                    }
                });
        return result;
    }
}
