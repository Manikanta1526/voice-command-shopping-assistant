package com.voiceshopping.service;

import com.voiceshopping.model.ShoppingItem;
import com.voiceshopping.model.ShoppingHistory;
import com.voiceshopping.parser.CommandParser;
import com.voiceshopping.repository.ShoppingItemRepository;
import com.voiceshopping.repository.ShoppingHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ShoppingItemService {

    private final ShoppingItemRepository itemRepository;
    private final ShoppingHistoryRepository historyRepository;
    private final CommandParser parser;

    public List<ShoppingItem> getAllItems() {
        return itemRepository.findAllByOrderByCategoryAscCreatedAtDesc();
    }

    public List<ShoppingItem> getActiveItems() {
        return itemRepository.findByPurchasedFalseOrderByCategoryAscCreatedAtDesc();
    }

    public Optional<ShoppingItem> getById(Long id) {
        return itemRepository.findById(id);
    }

    @Transactional
    public ShoppingItem addItem(String name, Integer quantity, String unit, String brand) {
        String category = parser.categorize(name);
        Optional<ShoppingItem> existing = itemRepository.findByNameIgnoreCaseAndPurchasedFalse(name);
        if (existing.isPresent()) {
            ShoppingItem item = existing.get();
            item.setQuantity(item.getQuantity() + (quantity != null ? quantity : 1));
            if (unit != null) item.setUnit(unit);
            if (brand != null) item.setBrand(brand);
            return itemRepository.save(item);
        }
        ShoppingItem item = ShoppingItem.builder()
                .name(name)
                .quantity(quantity != null ? quantity : 1)
                .unit(unit)
                .brand(brand)
                .category(category)
                .purchased(false)
                .build();
        return itemRepository.save(item);
    }

    @Transactional
    public ShoppingItem updateItem(Long id, String name, Integer quantity, String unit, String brand, Boolean purchased) {
        ShoppingItem item = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found: " + id));
        if (name != null) {
            item.setName(name);
            item.setCategory(parser.categorize(name));
        }
        if (quantity != null) item.setQuantity(quantity);
        if (unit != null) item.setUnit(unit);
        if (brand != null) item.setBrand(brand);
        if (purchased != null) {
            item.setPurchased(purchased);
            if (purchased) {
                recordHistory(item.getName(), item.getCategory());
            }
        }
        return itemRepository.save(item);
    }

    @Transactional
    public void deleteItem(Long id) {
        itemRepository.deleteById(id);
    }

    @Transactional
    public Optional<ShoppingItem> removeByName(String name) {
        Optional<ShoppingItem> item = itemRepository.findByNameIgnoreCaseAndPurchasedFalse(name);
        item.ifPresent(itemRepository::delete);
        return item;
    }

    @Transactional
    public Optional<ShoppingItem> updateQuantityByName(String name, Integer quantity) {
        Optional<ShoppingItem> opt = itemRepository.findByNameIgnoreCaseAndPurchasedFalse(name);
        if (opt.isPresent()) {
            ShoppingItem item = opt.get();
            item.setQuantity(quantity);
            return Optional.of(itemRepository.save(item));
        }
        return Optional.empty();
    }

    private void recordHistory(String itemName, String category) {
        Optional<ShoppingHistory> hist = historyRepository.findByItemNameIgnoreCase(itemName);
        if (hist.isPresent()) {
            ShoppingHistory h = hist.get();
            h.setPurchaseCount(h.getPurchaseCount() + 1);
            h.setLastPurchased(LocalDateTime.now());
            historyRepository.save(h);
        } else {
            historyRepository.save(ShoppingHistory.builder()
                    .itemName(itemName)
                    .category(category)
                    .purchaseCount(1)
                    .lastPurchased(LocalDateTime.now())
                    .build());
        }
    }
}
