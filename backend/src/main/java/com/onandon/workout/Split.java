package com.onandon.workout;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public enum Split {
    CHEST_BICEPS("Chest + Biceps", regions(
            "Upper chest", "chest", "Mid chest", "chest", "Lower chest", "chest",
            "Biceps – long head", "biceps", "Biceps – short head", "biceps", "Brachialis", "biceps")),
    BACK_TRICEPS("Back + Triceps", regions(
            "Lats", "back", "Mid back", "back", "Lower back", "back",
            "Triceps – long head", "triceps", "Triceps – lateral head", "triceps")),
    SHOULDERS("Shoulders", regions(
            "Front delts", "shoulders", "Side delts", "shoulders", "Rear delts", "shoulders", "Traps", "shoulders")),
    LEGS("Legs", regions(
            "Quads", "legs", "Hamstrings", "legs", "Glutes", "legs", "Calves", "legs"));

    private final String label;
    private final Map<String, String> regionToGroup;

    Split(String label, Map<String, String> regionToGroup) {
        this.label = label;
        this.regionToGroup = regionToGroup;
    }

    public String label() {
        return label;
    }

    /** Regions in the order they should be trained. */
    public List<String> regions() {
        return List.copyOf(regionToGroup.keySet());
    }

    public Set<String> muscleGroups() {
        return new LinkedHashSet<>(regionToGroup.values());
    }

    public String groupOf(String region) {
        return regionToGroup.get(region);
    }

    private static Map<String, String> regions(String... pairs) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put(pairs[i], pairs[i + 1]);
        }
        return map;
    }
}
