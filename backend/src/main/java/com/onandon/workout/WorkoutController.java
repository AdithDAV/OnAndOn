package com.onandon.workout;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class WorkoutController {

    private final ExerciseCatalog catalog;
    private final WorkoutRepository workouts;

    public WorkoutController(ExerciseCatalog catalog, WorkoutRepository workouts) {
        this.catalog = catalog;
        this.workouts = workouts;
    }

    public record SplitInfo(Split id, String label, List<String> regions) {
    }

    @GetMapping("/splits")
    public List<SplitInfo> splits() {
        return Arrays.stream(Split.values()).map(s -> new SplitInfo(s, s.label(), s.regions())).toList();
    }

    @GetMapping("/exercises")
    public List<Exercise> exercises(@RequestParam(required = false) Split split,
                                    @RequestParam(required = false) String region,
                                    @RequestParam(required = false) Set<Equipment> equipment) {
        return catalog.all().stream()
                .filter(e -> split == null || e.split() == split)
                .filter(e -> region == null || e.region().equalsIgnoreCase(region))
                .filter(e -> equipment == null || equipment.isEmpty() || equipment.contains(e.equipment()))
                .toList();
    }

    @GetMapping("/exercises/suggest")
    public List<Suggestion> suggest(@RequestParam Split split, @RequestParam(required = false) Set<Equipment> equipment) {
        Set<Equipment> available = equipment == null || equipment.isEmpty()
                ? EnumSet.allOf(Equipment.class) : EnumSet.copyOf(equipment);
        return catalog.suggest(split, available);
    }

    public record StartWorkout(@NotNull LocalDate date, @NotNull Split split) {
    }

    public record SetRequest(@NotBlank String exerciseId, @Min(1) int reps, @PositiveOrZero double weight,
                             @Pattern(regexp = "kg|lb") String unit) {
    }

    @PostMapping("/workouts")
    @ResponseStatus(HttpStatus.CREATED)
    public WorkoutSession start(@Valid @RequestBody StartWorkout req) {
        return workouts.save(new WorkoutSession(req.date(), req.split()));
    }

    @GetMapping("/workouts")
    public List<WorkoutSession> list(@RequestParam(required = false) LocalDate date) {
        return date == null ? workouts.findTop20ByOrderByDateDescIdDesc() : workouts.findByDateOrderByIdAsc(date);
    }

    @GetMapping("/workouts/{id}")
    public WorkoutSession get(@PathVariable Long id) {
        return find(id);
    }

    @PostMapping("/workouts/{id}/sets")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public LoggedSet logSet(@PathVariable Long id, @Valid @RequestBody SetRequest req) {
        WorkoutSession session = find(id);
        Exercise exercise = catalog.byId(req.exerciseId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown exercise " + req.exerciseId()));
        LoggedSet set = session.addSet(exercise, req.reps(), req.weight(), req.unit() == null ? "kg" : req.unit());
        workouts.save(session);
        return set;
    }

    @DeleteMapping("/workouts/{id}/sets/{index}")
    @Transactional
    public WorkoutSession deleteSet(@PathVariable Long id, @PathVariable int index) {
        WorkoutSession session = find(id);
        if (index < 0 || index >= session.getSets().size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        session.removeSet(index);
        return workouts.save(session);
    }

    @DeleteMapping("/workouts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        workouts.delete(find(id));
    }

    /** Total volume per exercise for a session, handy for the history screen. */
    @GetMapping("/workouts/{id}/volume")
    public Map<String, Double> volume(@PathVariable Long id) {
        return find(id).getSets().stream().collect(Collectors.groupingBy(LoggedSet::exerciseName,
                java.util.LinkedHashMap::new, Collectors.summingDouble(s -> s.reps() * s.weight())));
    }

    private WorkoutSession find(Long id) {
        return workouts.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
