package com.onandon.nutrition;

import java.util.Optional;

/**
 * Turns a meal photo into an ingredient list with grams ("150g chicken breast\n200g rice").
 * Recognising food in photos needs a paid vision API, so the default implementation is
 * disabled and the app falls back to the user typing the ingredients next to the photo.
 */
public interface PhotoAnalyzer {
    boolean isConfigured();

    Optional<String> describeIngredients(byte[] image, String contentType);
}
