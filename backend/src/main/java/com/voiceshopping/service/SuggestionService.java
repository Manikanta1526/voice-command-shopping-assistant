package com.voiceshopping.service;

import com.voiceshopping.model.ShoppingHistory;
import com.voiceshopping.model.ShoppingItem;
import com.voiceshopping.repository.ShoppingHistoryRepository;
import com.voiceshopping.repository.ShoppingItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SuggestionService {

    private final ShoppingHistoryRepository historyRepository;
    private final ShoppingItemRepository itemRepository;

    // Smart suggestions from history
    public List<Map<String, Object>> getSmartSuggestions() {
        List<ShoppingHistory> top = historyRepository.findTop5ByOrderByPurchaseCountDesc();
        Set<String> activeNames = itemRepository.findByPurchasedFalseOrderByCategoryAscCreatedAtDesc()
                .stream()
                .map(i -> i.getName().toLowerCase())
                .collect(Collectors.toSet());

        List<Map<String, Object>> suggestions = new ArrayList<>();
        for (ShoppingHistory h : top) {
            if (!activeNames.contains(h.getItemName().toLowerCase())) {
                Map<String, Object> s = new HashMap<>();
                s.put("item", h.getItemName());
                s.put("category", h.getCategory());
                s.put("purchaseCount", h.getPurchaseCount());
                s.put("message", "You usually buy " + h.getItemName() + ". Add it to your list?");
                suggestions.add(s);
            }
        }
        return suggestions;
    }

    // Seasonal suggestions
    public Map<String, Object> getSeasonalSuggestions() {
        Month month = LocalDate.now().getMonth();
        String season;
        List<String> items;

        if (month == Month.MARCH || month == Month.APRIL || month == Month.MAY ||
            month == Month.JUNE || month == Month.JULY || month == Month.AUGUST) {
            season = "Summer";
            items = List.of("Mango", "Watermelon", "Lemon", "Cucumber", "Coconut Water");
        } else if (month == Month.SEPTEMBER || month == Month.OCTOBER || month == Month.NOVEMBER) {
            season = "Monsoon / Autumn";
            items = List.of("Corn", "Ginger", "Turmeric", "Green Tea", "Soup Mix");
        } else {
            season = "Winter";
            items = List.of("Oranges", "Carrots", "Spinach", "Sweet Potato", "Gajar Halwa Mix");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("season", season);
        result.put("items", items);
        result.put("message", season + " picks for you");
        return result;
    }

    // Substitutes
    private static final Map<String, List<String>> SUBSTITUTES = Map.ofEntries(
            Map.entry("milk", List.of("Almond Milk", "Soy Milk", "Oat Milk")),
            Map.entry("butter", List.of("Margarine", "Ghee", "Coconut Oil")),
            Map.entry("sugar", List.of("Jaggery", "Honey", "Stevia")),
            Map.entry("bread", List.of("Whole Wheat Bread", "Multigrain Bread", "Gluten-Free Bread")),
            Map.entry("egg", List.of("Flaxseed Meal", "Chia Seeds", "Banana")),
            Map.entry("rice", List.of("Quinoa", "Brown Rice", "Millet")),
            Map.entry("wheat flour", List.of("Almond Flour", "Coconut Flour", "Oat Flour")),
            Map.entry("toothpaste", List.of("Herbal Toothpaste", "Baking Soda", "Neem Toothpaste"))
    );

    public Map<String, Object> getSubstitutes(String product) {
        String key = product.toLowerCase().trim();
        List<String> subs = SUBSTITUTES.getOrDefault(key, List.of("No specific substitutes found. Try a similar category item."));
        Map<String, Object> result = new HashMap<>();
        result.put("product", product);
        result.put("substitutes", subs);
        return result;
    }
}
