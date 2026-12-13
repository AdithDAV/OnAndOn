package com.onandon.nutrition.claude;

import com.onandon.nutrition.MealItem;
import com.onandon.nutrition.PhotoAnalyzer.PhotoAnalysis;
import com.onandon.nutrition.PhotoAnalyzer.PhotoAnalysisException;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Claude is faked here: no network, no API key, no cost. */
class ClaudePhotoAnalyzerTest {

    static class FakeGateway implements ClaudeGateway {
        ClaudeMealEstimate answer;
        String system;
        String userText;
        String imageBase64;
        String mediaType;

        @Override
        public ClaudeMealEstimate estimate(String system, String userText, String imageBase64, String mediaType) {
            this.system = system;
            this.userText = userText;
            this.imageBase64 = imageBase64;
            this.mediaType = mediaType;
            return answer;
        }
    }

    final FakeGateway gateway = new FakeGateway();
    final ClaudePhotoAnalyzer analyzer = new ClaudePhotoAnalyzer(gateway);
    final byte[] photo = {1, 2, 3};

    static ClaudeMealEstimate.Item item(String name, double grams, double calories) {
        return new ClaudeMealEstimate.Item(name, grams, calories, 5, 20, 4, 2, 0);
    }

    @Test
    void cavaBowlPhotoComesBackAsAnEditableBreakdown() {
        gateway.answer = new ClaudeMealEstimate("Cava bowl",
                List.of(item("Saffron basmati rice", 150, 210), item("Falafel", 60, 140), item("Crumbled feta", 28, 90)),
                "Assumed a regular-size bowl");

        PhotoAnalysis result = analyzer.analyze(photo, "image/jpeg", "Cava bowl").orElseThrow();

        assertThat(gateway.imageBase64).isEqualTo(Base64.getEncoder().encodeToString(photo));
        assertThat(gateway.mediaType).isEqualTo("image/jpeg");
        assertThat(gateway.userText).contains("Cava bowl");
        assertThat(result.mealName()).isEqualTo("Cava bowl");
        assertThat(result.items()).extracting(MealItem::name)
                .containsExactly("Saffron basmati rice", "Falafel", "Crumbled feta");
        assertThat(result.items()).allMatch(i -> i.estimated() && i.recognized());
        assertThat(result.items().stream().mapToInt(MealItem::calories).sum()).isEqualTo(440);
        assertThat(result.notes()).isEqualTo("Assumed a regular-size bowl");
    }

    @Test
    void instructionsCarryTheRulesFromTheCalorieChats() {
        gateway.answer = new ClaudeMealEstimate("Shake", List.of(item("Banana", 120, 107)), null);
        analyzer.analyze(photo, "image/png", null);

        assertThat(gateway.system).contains("single number").contains("higher estimate").contains("added sugar");
        assertThat(gateway.userText).doesNotContain("notes");
    }

    @Test
    void caloriesAreOneWholeNumberRoundedUp() {
        gateway.answer = new ClaudeMealEstimate("Snack",
                List.of(new ClaudeMealEstimate.Item("Almonds", 28.0, 163.2, -1, 6, 14, 3.5, 0)), null);

        MealItem almonds = analyzer.analyze(photo, "image/jpeg", null).orElseThrow().items().getFirst();

        assertThat(almonds.calories()).isEqualTo(164);
        assertThat(almonds.protein()).isZero();
    }

    @Test
    void noFoodInThePhotoSaysWhy() {
        gateway.answer = new ClaudeMealEstimate(null, List.of(), "I can't see any food in this photo");

        assertThatThrownBy(() -> analyzer.analyze(photo, "image/jpeg", null))
                .isInstanceOf(PhotoAnalysisException.class)
                .hasMessageContaining("can't see any food");
    }

    @Test
    void noItemsAndNoReasonIsTreatedAsNotRecognised() {
        gateway.answer = new ClaudeMealEstimate(null, List.of(), "");

        assertThat(analyzer.analyze(photo, "image/jpeg", null)).isEqualTo(Optional.empty());
    }

    @Test
    void unsupportedOrHugePicturesAreRefusedWithoutCallingClaude() {
        assertThatThrownBy(() -> analyzer.analyze(photo, "image/heic", null)).hasMessageContaining("JPEG");
        assertThatThrownBy(() -> analyzer.analyze(new byte[ClaudePhotoAnalyzer.MAX_IMAGE_BYTES + 1], "image/jpeg", null))
                .hasMessageContaining("5 MB");
        assertThat(gateway.system).isNull();
    }
}
