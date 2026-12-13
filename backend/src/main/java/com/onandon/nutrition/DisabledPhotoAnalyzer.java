package com.onandon.nutrition;

import java.util.Optional;

public class DisabledPhotoAnalyzer implements PhotoAnalyzer {
    @Override
    public boolean isConfigured() {
        return false;
    }

    @Override
    public Optional<String> describeIngredients(byte[] image, String contentType) {
        return Optional.empty();
    }
}
