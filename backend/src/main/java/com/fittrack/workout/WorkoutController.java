package com.fittrack.workout;

import com.fittrack.exercise.EquipmentParser;
import com.fittrack.exercise.SplitDay;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/workouts")
public class WorkoutController {

    private final WorkoutService service;

    public WorkoutController(WorkoutService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkoutSession start(@RequestBody StartSessionRequest request) {
        return service.start(request);
    }

    @GetMapping
    public List<WorkoutSession> list(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate end = to == null ? LocalDate.now() : to;
        LocalDate start = from == null ? end.minusDays(30) : from;
        return service.list(start, end);
    }

    /** Today's suggested session. Without a day, it follows the split rotation. */
    @GetMapping("/plan")
    public TodayPlan plan(@RequestParam(required = false) SplitDay day,
                          @RequestParam(required = false) String equipment) {
        return service.plan(day, EquipmentParser.parse(equipment));
    }

    @GetMapping("/{id}")
    public WorkoutSession get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping("/{id}/sets")
    @ResponseStatus(HttpStatus.CREATED)
    public WorkoutSet logSet(@PathVariable long id, @Valid @RequestBody LogSetRequest request) {
        return service.logSet(id, request);
    }

    @DeleteMapping("/{id}/sets/{setId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSet(@PathVariable long id, @PathVariable long setId) {
        service.deleteSet(id, setId);
    }

    @PutMapping("/{id}/finish")
    public WorkoutSession finish(@PathVariable long id) {
        return service.finish(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }
}
