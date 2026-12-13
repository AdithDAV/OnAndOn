package com.onandon.day;

import com.onandon.nutrition.Meal;
import com.onandon.nutrition.MealItem;
import com.onandon.nutrition.MealRepository;
import com.onandon.workout.WorkoutRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/days")
public class DayController {

    private final DayLogRepository days;
    private final MealRepository meals;
    private final WorkoutRepository workouts;
    private final PersonalStatsProvider stats;
    private final DaySummaryCalculator calculator = new DaySummaryCalculator();

    public DayController(DayLogRepository days, MealRepository meals, WorkoutRepository workouts, PersonalStatsProvider stats) {
        this.days = days;
        this.meals = meals;
        this.workouts = workouts;
        this.stats = stats;
    }

    public record BurnRequest(@PositiveOrZero int totalBurn, @PositiveOrZero int activeBurn) {
    }

    @PutMapping("/{date}/burn")
    public DayLog setBurn(@PathVariable LocalDate date, @Valid @RequestBody BurnRequest req) {
        if (req.activeBurn() > req.totalBurn()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Active calories cannot exceed total burn");
        }
        return days.save(new DayLog(date, req.totalBurn(), req.activeBurn()));
    }

    @GetMapping("/{date}/burn")
    public org.springframework.http.ResponseEntity<DayLog> getBurn(@PathVariable LocalDate date) {
        return days.findById(date).map(org.springframework.http.ResponseEntity::ok)
                .orElse(org.springframework.http.ResponseEntity.noContent().build());
    }

    @GetMapping("/{date}/summary")
    public DaySummary summary(@PathVariable LocalDate date) {
        List<MealItem> items = meals.findByDateOrderByIdAsc(date).stream().flatMap(m -> m.getItems().stream()).toList();
        DayIntake intake = new DayIntake(
                items.stream().mapToInt(MealItem::calories).sum(),
                items.stream().mapToDouble(MealItem::protein).sum(),
                items.stream().mapToDouble(MealItem::carbs).sum(),
                items.stream().mapToDouble(MealItem::fat).sum(),
                items.stream().mapToDouble(MealItem::fiber).sum(),
                items.stream().mapToDouble(MealItem::addedSugar).sum());
        BurnEntry burn = days.findById(date).map(d -> new BurnEntry(d.getTotalBurn(), d.getActiveBurn())).orElse(null);
        int sets = workouts.findByDateOrderByIdAsc(date).stream().mapToInt(w -> w.getSets().size()).sum();
        return calculator.summarize(date, intake, burn, stats.get(), sets);
    }

    @GetMapping("/stats")
    public java.util.Map<String, Object> personalStats() {
        PersonalStats s = stats.get();
        return java.util.Map.of("goal", s.goal(), "proteinTarget", s.proteinTarget(), "fiberTarget", s.fiberTarget(),
                "fromLocalFile", stats.isUsingLocalFile());
    }
}
