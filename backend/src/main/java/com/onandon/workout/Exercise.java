package com.onandon.workout;

import java.util.List;

public record Exercise(String id, String name, Split split, String muscleGroup, String region,
                       Equipment equipment, String machine, List<String> cues, String feelIt) {
}
