package com.onandon.nutrition;

import java.util.List;
import java.util.Optional;

/**
 * Turns a meal photo into an editable per-item breakdown. The default implementation is disabled;
 * setting ANTHROPIC_API_KEY switches on the Claude implementation.
 */
public interface PhotoAnalyzer {
    boolean isConfigured();

    /**
     * @param hint optional words typed next to the photo, e.g. "Cava bowl" or "whey shake, 32 g scoop"
     * @return empty when no food could be recognised
     * @throws PhotoAnalysisException when the estimate service fails
     */
    Optional<PhotoAnalysis> analyze(byte[] image, String contentType, String hint);

    /** Items as estimated, plus any assumption worth checking. */
    record PhotoAnalysis(String mealName, List<MealItem> items, String notes) {
    }

    class PhotoAnalysisException extends RuntimeException {
        public PhotoAnalysisException(String message) {
            super(message);
        }

        public PhotoAnalysisException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
