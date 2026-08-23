package com.voiceshopping.controller;

import com.voiceshopping.model.ShoppingItem;
import com.voiceshopping.service.ShoppingItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ShoppingItemController {

    private final ShoppingItemService itemService;

    @GetMapping
    public List<ShoppingItem> getAll(@RequestParam(required = false, defaultValue = "false") boolean activeOnly) {
        return activeOnly ? itemService.getActiveItems() : itemService.getAllItems();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShoppingItem> getById(@PathVariable Long id) {
        return itemService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ShoppingItem create(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        Integer quantity = body.get("quantity") != null ? ((Number) body.get("quantity")).intValue() : 1;
        String unit = (String) body.get("unit");
        String brand = (String) body.get("brand");
        return itemService.addItem(name, quantity, unit, brand);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ShoppingItem> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            String name = (String) body.get("name");
            Integer quantity = body.get("quantity") != null ? ((Number) body.get("quantity")).intValue() : null;
            String unit = (String) body.get("unit");
            String brand = (String) body.get("brand");
            Boolean purchased = body.get("purchased") != null ? (Boolean) body.get("purchased") : null;
            return ResponseEntity.ok(itemService.updateItem(id, name, quantity, unit, brand, purchased));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        itemService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }
}
