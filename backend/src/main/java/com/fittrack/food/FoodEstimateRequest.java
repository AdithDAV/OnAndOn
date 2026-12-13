package com.fittrack.food;

import java.util.List;

/**
 * Ask for a calorie breakdown from a photo, a typed ingredient list, or both.
 *
 * @param imageBase64     JPEG or PNG bytes, base64 encoded (the app shrinks photos first)
 * @param description     e.g. "Cava bowl: rice, falafel, crumbled feta..." or "Oikos Triple Zero 130 g"
 * @param correction      a follow-up such as "the yogurt is Chobani, not Oikos"
 * @param previousItems   the breakdown being corrected, so the estimate changes only what was corrected
 */
public record FoodEstimateRequest(
        String imageBase64,
        String imageMediaType,
        String description,
        String correction,
        List<FoodItem> previousItems
) {
    public boolean isEmpty() {
        return (imageBase64 == null || imageBase64.isBlank()) && (description == null || description.isBlank());
    }
}
