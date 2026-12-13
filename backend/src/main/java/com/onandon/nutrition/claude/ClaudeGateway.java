package com.onandon.nutrition.claude;

/** One call to Claude, behind an interface so tests never touch the network. */
@FunctionalInterface
public interface ClaudeGateway {

    /** @throws com.onandon.nutrition.PhotoAnalyzer.PhotoAnalysisException when the call fails or Claude declines */
    ClaudeMealEstimate estimate(String system, String userText, String imageBase64, String mediaType);
}
