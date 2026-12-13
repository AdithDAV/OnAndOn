package com.onandon.nutrition;

import java.util.Optional;

public class DisabledPhotoAnalyzer implements PhotoAnalyzer {
    @Override
    public boolean isConfigured() {
        return false;
    }

    @Override
    public Optional<PhotoAnalysis> analyze(byte[] image, String contentType, String hint) {
        return Optional.empty();
    }
}
