package com.onandon.nutrition;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses free-text ingredient lists such as "150g chicken breast", "White rice - 200 g",
 * "2 eggs" or "protein bar: 200-250 kcal". Lines are split on newlines and commas.
 */
@Component
public class IngredientParser {

    private static final String NUM = "(\\d+(?:[.,]\\d+)?)";
    private static final String UNIT = "(g|gr|grams?|kg|ml|oz|ounces?)";
    private static final Pattern MANUAL_KCAL = Pattern.compile(
            "^(.*?)[\\s:=-]*" + NUM + "(?:\\s*(?:-|–|to)\\s*" + NUM + ")?\\s*(?:kcal|cal|calories)$");
    private static final Pattern AMOUNT_FIRST = Pattern.compile("^" + NUM + "\\s*" + UNIT + "\\b\\s*(?:of\\s+)?(.+)$");
    private static final Pattern AMOUNT_LAST = Pattern.compile("^(.+?)[\\s:=(-]*" + NUM + "\\s*" + UNIT + "\\)?$");
    private static final Pattern COUNT_FIRST = Pattern.compile("^" + NUM + "\\s*x?\\s+(.+)$");
    private static final Pattern COUNT_LAST = Pattern.compile("^(.+?)\\s*[x×]\\s*" + NUM + "$");

    public List<ParsedIngredient> parse(String text) {
        List<ParsedIngredient> result = new ArrayList<>();
        if (text == null) {
            return result;
        }
        for (String raw : text.split("[\\n;,]")) {
            if (!raw.isBlank()) {
                result.add(parseLine(raw));
            }
        }
        return result;
    }

    public ParsedIngredient parseLine(String raw) {
        String line = raw.trim().toLowerCase(Locale.ROOT).replaceAll("^[-*•]\\s*", "").replaceAll("\\s+", " ");

        Matcher m = MANUAL_KCAL.matcher(line);
        if (m.matches()) {
            double low = num(m.group(2));
            double high = m.group(3) == null ? low : num(m.group(3));
            return new ParsedIngredient(clean(m.group(1)), null, null, CalorieRange.single(low, high));
        }
        m = AMOUNT_FIRST.matcher(line);
        if (m.matches()) {
            return new ParsedIngredient(clean(m.group(3)), toGrams(num(m.group(1)), m.group(2)), null, null);
        }
        m = AMOUNT_LAST.matcher(line);
        if (m.matches()) {
            return new ParsedIngredient(clean(m.group(1)), toGrams(num(m.group(2)), m.group(3)), null, null);
        }
        m = COUNT_FIRST.matcher(line);
        if (m.matches()) {
            return new ParsedIngredient(clean(m.group(2)), null, num(m.group(1)), null);
        }
        m = COUNT_LAST.matcher(line);
        if (m.matches()) {
            return new ParsedIngredient(clean(m.group(1)), null, num(m.group(2)), null);
        }
        return new ParsedIngredient(clean(line), null, null, null);
    }

    private static double num(String s) {
        return Double.parseDouble(s.replace(',', '.'));
    }

    private static double toGrams(double amount, String unit) {
        return switch (unit) {
            case "kg" -> amount * 1000;
            case "oz", "ounce", "ounces" -> Math.round(amount * 28.3495 * 10) / 10.0;
            default -> amount; // g and ml (ml treated as grams for drinks)
        };
    }

    private static String clean(String name) {
        return name.replaceAll("^[\\s:=(-]+|[\\s:=)-]+$", "").trim();
    }
}
