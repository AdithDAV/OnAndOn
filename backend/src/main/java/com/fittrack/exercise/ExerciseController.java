package com.fittrack.exercise;

import com.fittrack.common.NotFoundException;
import com.fittrack.workout.ExerciseHistory;
import com.fittrack.workout.WorkoutService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/exercises")
public class ExerciseController {

    private final ExerciseCatalog catalog;
    private final SuggestionService suggestions;
    private final WorkoutService workouts;

    public ExerciseController(ExerciseCatalog catalog, SuggestionService suggestions, WorkoutService workouts) {
        this.catalog = catalog;
        this.suggestions = suggestions;
        this.workouts = workouts;
    }

    @GetMapping
    public List<Exercise> list(@RequestParam(required = false) Muscle muscle) {
        return muscle == null ? catalog.all() : catalog.byMuscle(muscle);
    }

    @GetMapping("/{id}")
    public Exercise get(@PathVariable String id) {
        return catalog.findById(id).orElseThrow(() -> new NotFoundException("Exercise " + id + " not found"));
    }

    @GetMapping("/{id}/alternatives")
    public List<Exercise> alternatives(@PathVariable String id, @RequestParam(required = false) String equipment) {
        get(id);
        return suggestions.alternatives(id, EquipmentParser.parse(equipment));
    }

    @GetMapping("/{id}/history")
    public ExerciseHistory history(@PathVariable String id) {
        return workouts.history(id);
    }
}
