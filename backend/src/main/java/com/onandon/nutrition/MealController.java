package com.onandon.nutrition;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/meals")
public class MealController {

    private final NutritionEstimator estimator;
    private final MealRepository meals;
    private final PhotoAnalyzer photoAnalyzer;

    public MealController(NutritionEstimator estimator, MealRepository meals, PhotoAnalyzer photoAnalyzer) {
        this.estimator = estimator;
        this.meals = meals;
        this.photoAnalyzer = photoAnalyzer;
    }

    public record EstimateRequest(@NotBlank String ingredients) {
    }

    public record MealRequest(@NotNull LocalDate date, String name, @NotNull List<MealItem> items) {
    }

    public record PhotoResult(boolean configured, String ingredients, List<MealItem> items, String message) {
    }

    @PostMapping("/estimate")
    public List<MealItem> estimate(@Valid @RequestBody EstimateRequest req) {
        return estimator.estimate(req.ingredients());
    }

    @PostMapping(value = "/estimate-photo", consumes = "multipart/form-data")
    public PhotoResult estimatePhoto(@RequestParam("photo") MultipartFile photo,
                                     @RequestParam(value = "hint", required = false) String hint) throws IOException {
        if (!photoAnalyzer.isConfigured()) {
            return new PhotoResult(false, null, List.of(),
                    "Photo recognition is not set up. Type what's on the plate with grams and it will be broken down.");
        }
        try {
            return photoAnalyzer.analyze(photo.getBytes(), photo.getContentType(), hint)
                    .map(a -> new PhotoResult(true, asIngredientLines(a.items()), a.items(), a.notes()))
                    .orElse(new PhotoResult(true, null, List.of(), "Couldn't recognise the food in this photo."));
        } catch (PhotoAnalyzer.PhotoAnalysisException e) {
            return new PhotoResult(true, null, List.of(), e.getMessage());
        }
    }

    /** "150g Chicken breast" lines, so the estimate can also be edited as text and re-run. */
    static String asIngredientLines(List<MealItem> items) {
        StringBuilder text = new StringBuilder();
        for (MealItem i : items) {
            if (!text.isEmpty()) text.append('\n');
            if (i.grams() != null) text.append(Math.round(i.grams())).append("g ");
            text.append(i.name());
        }
        return text.toString();
    }

    @GetMapping
    public List<Meal> list(@RequestParam LocalDate date) {
        return meals.findByDateOrderByIdAsc(date);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Meal create(@Valid @RequestBody MealRequest req) {
        return meals.save(new Meal(req.date(), nameOrDefault(req.name()), req.items()));
    }

    @PutMapping("/{id}")
    public Meal update(@PathVariable Long id, @Valid @RequestBody MealRequest req) {
        Meal meal = meals.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        meal.replace(nameOrDefault(req.name()), req.items());
        return meals.save(meal);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        meals.deleteById(id);
    }

    private static String nameOrDefault(String name) {
        return name == null || name.isBlank() ? "Meal" : name.trim();
    }
}
