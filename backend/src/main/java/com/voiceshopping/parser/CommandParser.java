package com.voiceshopping.parser;

import com.voiceshopping.dto.ParsedCommand;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Simple rule-based NLP parser for voice shopping commands.
 * Supports English primarily; Hindi/Telugu commands are expected in English-like form
 * after speech recognition or simple keyword mapping.
 */
@Component
public class CommandParser {

    private static final Set<String> ADD_KEYWORDS = Set.of(
            "add", "buy", "need", "get", "purchase", "i need", "i want", "put",
            "खरीदो", "जोड़ो", "चाहिए", "लाओ", "add chey", "kavali", "konandi"
    );

    private static final Set<String> REMOVE_KEYWORDS = Set.of(
            "remove", "delete", "drop", "cancel", "take off",
            "हटाओ", "निकालो", "remove chey", "teeyandi"
    );

    private static final Set<String> UPDATE_KEYWORDS = Set.of(
            "change", "update", "set", "modify", "make it",
            "बदलो", "change chey"
    );

    private static final Set<String> SEARCH_KEYWORDS = Set.of(
            "find", "search", "look for", "show me", "where",
            "खोजो", "ढूंढो", "find chey", "chupinchu"
    );

    private static final Map<String, String> UNIT_MAP = Map.ofEntries(
            Map.entry("bottle", "bottles"), Map.entry("bottles", "bottles"),
            Map.entry("pack", "packs"), Map.entry("packs", "packs"),
            Map.entry("kg", "kg"), Map.entry("kilo", "kg"), Map.entry("kilos", "kg"),
            Map.entry("liter", "liters"), Map.entry("liters", "liters"), Map.entry("litre", "liters"),
            Map.entry("piece", "pieces"), Map.entry("pieces", "pieces"),
            Map.entry("dozen", "dozen"), Map.entry("box", "boxes"), Map.entry("boxes", "boxes"),
            Map.entry("bag", "bags"), Map.entry("bags", "bags")
    );

    private static final Map<String, String> CATEGORY_MAP = new HashMap<>();
    static {
        // Dairy
        for (String s : List.of("milk", "cheese", "butter", "yogurt", "curd", "cream", "ghee", "paneer"))
            CATEGORY_MAP.put(s, "Dairy");
        // Produce
        for (String s : List.of("apple", "apples", "banana", "bananas", "orange", "oranges", "mango", "mangoes",
                "watermelon", "lemon", "lemons", "carrot", "carrots", "spinach", "tomato", "tomatoes",
                "potato", "potatoes", "onion", "onions", "cucumber", "lettuce"))
            CATEGORY_MAP.put(s, "Produce");
        // Bakery
        for (String s : List.of("bread", "bun", "cake", "biscuit", "cookies", "croissant"))
            CATEGORY_MAP.put(s, "Bakery");
        // Snacks
        for (String s : List.of("chips", "namkeen", "popcorn", "chocolate", "candy", "nuts"))
            CATEGORY_MAP.put(s, "Snacks");
        // Beverages
        for (String s : List.of("water", "juice", "soda", "coffee", "tea", "cola", "soft drink"))
            CATEGORY_MAP.put(s, "Beverages");
        // Household
        for (String s : List.of("detergent", "soap", "cleaner", "tissue", "paper", "bag"))
            CATEGORY_MAP.put(s, "Household");
        // Personal Care
        for (String s : List.of("toothpaste", "shampoo", "toothbrush", "lotion", "cream", "deodorant"))
            CATEGORY_MAP.put(s, "Personal Care");
    }

    public ParsedCommand parse(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return ParsedCommand.builder().action("UNKNOWN").originalText(rawText).build();
        }

        String text = rawText.toLowerCase().trim()
                .replaceAll("[^a-z0-9\\s.]", " ")
                .replaceAll("\\s+", " ");

        String action = detectAction(text);
        Integer quantity = extractQuantity(text);
        String unit = extractUnit(text);
        Double maxPrice = extractMaxPrice(text);
        boolean organic = text.contains("organic") || text.contains("जैविक");
        String brand = extractBrand(text);
        String item = extractItem(text, action, quantity, unit, brand);

        return ParsedCommand.builder()
                .action(action)
                .item(item)
                .quantity(quantity != null ? quantity : 1)
                .unit(unit)
                .brand(brand)
                .maxPrice(maxPrice)
                .organic(organic)
                .originalText(rawText)
                .build();
    }

    private String detectAction(String text) {
        for (String k : SEARCH_KEYWORDS) {
            if (text.contains(k)) return "SEARCH";
        }
        for (String k : REMOVE_KEYWORDS) {
            if (text.contains(k)) return "REMOVE";
        }
        for (String k : UPDATE_KEYWORDS) {
            if (text.contains(k) && (text.contains("quantity") || text.contains("to ") || text.contains("qty"))) {
                return "UPDATE";
            }
        }
        for (String k : ADD_KEYWORDS) {
            if (text.contains(k)) return "ADD";
        }
        // Default to ADD if it looks like an item
        if (text.matches(".*\\b\\d+\\b.*") || text.split("\\s+").length <= 4) {
            return "ADD";
        }
        return "UNKNOWN";
    }

    private Integer extractQuantity(String text) {
        // Patterns: "2 bottles", "5 oranges", "quantity to 3", "make it 3"
        Pattern p = Pattern.compile("(?:quantity\\s*(?:to|=)?\\s*|to\\s+|make\\s+it\\s+)?(\\d+)\\s*(?:bottles?|packs?|kg|kilos?|liters?|litres?|pieces?|dozen|boxes?|bags?)?");
        Matcher m = p.matcher(text);
        if (m.find()) {
            try {
                return Integer.parseInt(m.group(1));
            } catch (NumberFormatException ignored) {}
        }
        // Standalone number near start
        Pattern p2 = Pattern.compile("^\\s*(\\d+)\\b");
        Matcher m2 = p2.matcher(text);
        if (m2.find()) {
            try {
                return Integer.parseInt(m2.group(1));
            } catch (NumberFormatException ignored) {}
        }
        return null;
    }

    private String extractUnit(String text) {
        for (Map.Entry<String, String> e : UNIT_MAP.entrySet()) {
            if (text.contains(e.getKey())) {
                return e.getValue();
            }
        }
        return null;
    }

    private Double extractMaxPrice(String text) {
        // "under 200", "below 200 rupees", "less than 150"
        Pattern p = Pattern.compile("(?:under|below|less\\s+than|max|upto|up\\s+to)\\s*(\\d+(?:\\.\\d+)?)\\s*(?:rupees?|rs|inr)?");
        Matcher m = p.matcher(text);
        if (m.find()) {
            try {
                return Double.parseDouble(m.group(1));
            } catch (NumberFormatException ignored) {}
        }
        return null;
    }

    private String extractBrand(String text) {
        // Simple known brands
        List<String> brands = List.of("nike", "adidas", "amul", "nestle", "colgate", "pepsodent",
                "britannia", "parle", "fortune", "saffola", "patanjali");
        for (String b : brands) {
            if (text.contains(b)) return capitalize(b);
        }
        return null;
    }

    private String extractItem(String text, String action, Integer qty, String unit, String brand) {
        String cleaned = text;

        // Remove action keywords
        for (String k : ADD_KEYWORDS) cleaned = cleaned.replace(k, " ");
        for (String k : REMOVE_KEYWORDS) cleaned = cleaned.replace(k, " ");
        for (String k : UPDATE_KEYWORDS) cleaned = cleaned.replace(k, " ");
        for (String k : SEARCH_KEYWORDS) cleaned = cleaned.replace(k, " ");

        // Remove quantity, unit, price phrases, brand
        cleaned = cleaned.replaceAll("\\b\\d+\\b", " ");
        if (unit != null) cleaned = cleaned.replace(unit, " ").replace(unit.replace("s", ""), " ");
        if (brand != null) cleaned = cleaned.replace(brand.toLowerCase(), " ");
        cleaned = cleaned.replaceAll("under\\s*\\d+.*", " ")
                .replaceAll("below\\s*\\d+.*", " ")
                .replaceAll("less\\s+than\\s*\\d+.*", " ")
                .replaceAll("rupees?", " ")
                .replaceAll("quantity\\s*(to|=)?", " ")
                .replaceAll("to\\s+", " ")
                .replaceAll("make\\s+it", " ")
                .replaceAll("organic", " ")
                .replaceAll("of\\s+", " ")
                .replaceAll("i\\s+", " ")
                .replaceAll("a\\s+", " ")
                .replaceAll("an\\s+", " ")
                .replaceAll("the\\s+", " ")
                .replaceAll("some\\s+", " ")
                .replaceAll("\\s+", " ")
                .trim();

        if (cleaned.isEmpty()) return null;

        // Take the main noun phrase (last meaningful words)
        String[] parts = cleaned.split("\\s+");
        if (parts.length == 0) return null;

        // Prefer known category items
        for (String part : parts) {
            if (CATEGORY_MAP.containsKey(part)) {
                return capitalize(part);
            }
        }

        // Otherwise join remaining
        String item = String.join(" ", parts);
        return capitalize(item);
    }

    public String categorize(String itemName) {
        if (itemName == null) return "Other";
        String lower = itemName.toLowerCase().trim();
        for (Map.Entry<String, String> e : CATEGORY_MAP.entrySet()) {
            if (lower.contains(e.getKey()) || e.getKey().contains(lower)) {
                return e.getValue();
            }
        }
        return "Other";
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }
}
