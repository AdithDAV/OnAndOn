package com.onandon.nutrition;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

public class FoodDatabase {

    private final List<FoodReference> foods;

    public FoodDatabase(List<FoodReference> foods) {
        this.foods = List.copyOf(foods);
    }

    public static FoodDatabase fromClasspath(String path) {
        try (InputStream in = new ClassPathResource(path).getInputStream()) {
            return new FoodDatabase(new ObjectMapper().readValue(in, new TypeReference<List<FoodReference>>() {
            }));
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load " + path, e);
        }
    }

    public List<FoodReference> all() {
        return foods;
    }

    /** Finds the food whose name or alias best (longest) matches whole words of the query. */
    public Optional<FoodReference> find(String query) {
        String q = " " + normalize(query) + " ";
        FoodReference best = null;
        int bestLength = 0;
        for (FoodReference food : foods) {
            for (String term : terms(food)) {
                String t = normalize(term);
                if (!t.isEmpty() && q.contains(" " + t + " ") && t.length() > bestLength) {
                    best = food;
                    bestLength = t.length();
                }
            }
        }
        return Optional.ofNullable(best);
    }

    private static List<String> terms(FoodReference food) {
        List<String> terms = new java.util.ArrayList<>(food.aliases());
        terms.add(food.name());
        return terms;
    }

    /** Lower-case, letters only, crude singular form of each word, British spelling folded. */
    static String normalize(String s) {
        return Arrays.stream(s.toLowerCase(Locale.ROOT).replace("yoghurt", "yogurt")
                        .replaceAll("[^a-z ]", " ").trim().split("\\s+"))
                .filter(w -> !w.isEmpty())
                .map(FoodDatabase::singular)
                .collect(Collectors.joining(" "));
    }

    private static String singular(String w) {
        if (w.length() > 4 && w.endsWith("oes")) {
            return w.substring(0, w.length() - 2);
        }
        if (w.length() > 3 && w.endsWith("s") && !w.endsWith("ss")) {
            return w.substring(0, w.length() - 1);
        }
        return w;
    }
}
