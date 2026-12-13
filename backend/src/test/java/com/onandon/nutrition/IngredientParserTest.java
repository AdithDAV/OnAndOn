package com.onandon.nutrition;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class IngredientParserTest {

    private final IngredientParser parser = new IngredientParser();

    @Test
    void parsesGramsBeforeName() {
        ParsedIngredient p = parser.parseLine("150g chicken breast");
        assertThat(p.name()).isEqualTo("chicken breast");
        assertThat(p.grams()).isEqualTo(150.0);
        assertThat(p.count()).isNull();
    }

    @Test
    void parsesGramsAfterNameWithSpacesAndDash() {
        ParsedIngredient p = parser.parseLine("White rice - 200 g");
        assertThat(p.name()).isEqualTo("white rice");
        assertThat(p.grams()).isEqualTo(200.0);
    }

    @Test
    void convertsKilogramsAndOunces() {
        assertThat(parser.parseLine("0.25kg oats").grams()).isEqualTo(250.0);
        assertThat(parser.parseLine("4 oz salmon").grams()).isCloseTo(113.4, org.assertj.core.data.Offset.offset(0.1));
    }

    @Test
    void parsesPieceCountsWithoutUnit() {
        ParsedIngredient p = parser.parseLine("2 eggs");
        assertThat(p.name()).isEqualTo("eggs");
        assertThat(p.count()).isEqualTo(2.0);
        assertThat(p.grams()).isNull();
    }

    @Test
    void parsesManualCalorieRangeAndKeepsTheHigherNumber() {
        ParsedIngredient p = parser.parseLine("protein bar: 200-250 kcal");
        assertThat(p.name()).isEqualTo("protein bar");
        assertThat(p.manualCalories()).isEqualTo(250.0);
    }

    @Test
    void splitsMultiLineAndCommaSeparatedLists() {
        List<ParsedIngredient> items = parser.parse("150g chicken breast\n200g rice, 1 banana\n\n");
        assertThat(items).extracting(ParsedIngredient::name)
                .containsExactly("chicken breast", "rice", "banana");
    }
}
