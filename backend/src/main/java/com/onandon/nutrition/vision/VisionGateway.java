package com.onandon.nutrition.vision;

/** One call to the vision model, behind an interface so tests never touch the network. */
@FunctionalInterface
public interface VisionGateway {

    /** @throws com.onandon.nutrition.PhotoAnalyzer.PhotoAnalysisException when the call fails or the model declines */
    VisionMealEstimate estimate(String system, String userText, String imageBase64, String mediaType);
}
