package com.fittrack.food;

import com.fittrack.profile.ProfileService;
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
@RequestMapping("/api/food")
public class FoodController {

    private final FoodService service;
    private final FoodEstimator estimator;
    private final ProfileService profiles;

    public FoodController(FoodService service, FoodEstimator estimator, ProfileService profiles) {
        this.service = service;
        this.estimator = estimator;
        this.profiles = profiles;
    }

    @GetMapping
    public List<FoodEntry> forDate(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.forDate(date == null ? LocalDate.now() : date);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FoodEntry create(@Valid @RequestBody FoodEntry entry) {
        return service.create(entry);
    }

    @PutMapping("/{id}")
    public FoodEntry update(@PathVariable long id, @Valid @RequestBody FoodEntry entry) {
        return service.update(id, entry);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }

    /** Suggest a breakdown from a photo and/or text. Nothing is saved here. */
    @PostMapping("/estimate")
    public FoodEstimate estimate(@RequestBody FoodEstimateRequest request) {
        if (request.isEmpty()) {
            throw new IllegalArgumentException("Send a photo or a description of the meal");
        }
        return estimator.estimate(request, profiles.get().getDietaryNotes());
    }
}
