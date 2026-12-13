package com.onandon.nutrition.vision;

import com.onandon.nutrition.MealItem;
import com.onandon.nutrition.PhotoAnalyzer;

import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/** Estimates a meal photo with a vision model, using your own ANTHROPIC_API_KEY. Nothing is saved until you press Save. */
public class VisionPhotoAnalyzer implements PhotoAnalyzer {

    private static final Set<String> IMAGE_TYPES = Set.of("image/jpeg", "image/png", "image/gif", "image/webp");
    /** The API takes pictures up to 5 MB; the app shrinks photos well below this before sending. */
    static final int MAX_IMAGE_BYTES = 5 * 1024 * 1024;

    static final String SYSTEM = """
            You are a nutrition coach helping a 25-year-old log meals while losing weight.
            Break the meal in the photo into its ingredients or components and estimate each one.
            Rules:
            - Give calories for each item as a single number, never a range. When unsure, use the higher estimate.
            - Estimate grams, protein, carbs, fat, fiber and added sugar for each item. Added sugar means sugar
              added in processing or cooking (syrups, sweetened sauces, sweetened drinks), not the natural sugar
              in fruit, milk or plain yogurt.
            - Notes typed with the photo (weights, brands, restaurant names) beat what the photo suggests.
            - For restaurant bowls and chains, use that restaurant's published portions when you know them.
            - Put any assumption worth checking in notes, briefly. If you can't see any food, return no items
              and say so in notes.
            """;

    private final VisionGateway gateway;

    public VisionPhotoAnalyzer(VisionGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public boolean isConfigured() {
        return true;
    }

    @Override
    public Optional<PhotoAnalysis> analyze(byte[] image, String contentType, String hint) {
        String mediaType = contentType == null ? "image/jpeg" : contentType.toLowerCase(Locale.ROOT);
        if (!IMAGE_TYPES.contains(mediaType)) {
            throw new PhotoAnalysisException("Send the photo as JPEG, PNG, GIF or WebP.");
        }
        if (image.length > MAX_IMAGE_BYTES) {
            throw new PhotoAnalysisException("The photo is over 5 MB. Try again with a smaller one.");
        }

        VisionMealEstimate answer = gateway.estimate(SYSTEM, userText(hint),
                Base64.getEncoder().encodeToString(image), mediaType);

        List<MealItem> items = answer.items() == null ? List.of() : answer.items().stream()
                .filter(i -> i.name() != null && !i.name().isBlank())
                .map(VisionPhotoAnalyzer::toMealItem)
                .toList();
        if (items.isEmpty()) {
            String reason = blankToNull(answer.notes());
            if (reason != null) throw new PhotoAnalysisException(reason);
            return Optional.empty();
        }
        return Optional.of(new PhotoAnalysis(blankToNull(answer.mealName()), items, blankToNull(answer.notes())));
    }

    static String userText(String hint) {
        String text = "Estimate the meal in this photo.";
        return blankToNull(hint) == null ? text : text + "\nMy notes about it: " + hint.trim();
    }

    private static MealItem toMealItem(VisionMealEstimate.Item i) {
        Double grams = i.grams() == null || i.grams() <= 0 ? null : round1(i.grams());
        return new MealItem(i.name().trim(), grams, (int) Math.ceil(Math.max(0, i.calories())),
                round1(i.protein()), round1(i.carbs()), round1(i.fat()), round1(i.fiber()), round1(i.addedSugar()),
                true, true);
    }

    private static double round1(double v) {
        return v <= 0 ? 0 : Math.round(v * 10.0) / 10.0;
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }
}
