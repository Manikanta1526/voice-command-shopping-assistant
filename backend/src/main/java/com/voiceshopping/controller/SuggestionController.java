package com.voiceshopping.controller;

import com.voiceshopping.service.SuggestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SuggestionController {

    private final SuggestionService suggestionService;

    @GetMapping("/suggestions")
    public List<Map<String, Object>> getSmartSuggestions() {
        return suggestionService.getSmartSuggestions();
    }

    @GetMapping("/seasonal")
    public Map<String, Object> getSeasonal() {
        return suggestionService.getSeasonalSuggestions();
    }

    @GetMapping("/substitutes/{product}")
    public Map<String, Object> getSubstitutes(@PathVariable String product) {
        return suggestionService.getSubstitutes(product);
    }
}
