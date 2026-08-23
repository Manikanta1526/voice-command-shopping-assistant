package com.voiceshopping.service;

import com.voiceshopping.dto.*;
import com.voiceshopping.model.Product;
import com.voiceshopping.model.ShoppingItem;
import com.voiceshopping.parser.CommandParser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CommandService {

    private final CommandParser parser;
    private final ShoppingItemService itemService;
    private final ProductService productService;

    public CommandResponse process(CommandRequest request) {
        String text = request.getText();
        ParsedCommand parsed = parser.parse(text);

        if (parsed.getAction() == null || "UNKNOWN".equals(parsed.getAction())) {
            return CommandResponse.builder()
                    .success(false)
                    .message("Sorry, I didn't understand that. Try saying 'Add milk' or 'Find toothpaste under 200'.")
                    .parsed(parsed)
                    .build();
        }

        switch (parsed.getAction()) {
            case "ADD":
                return handleAdd(parsed);
            case "REMOVE":
                return handleRemove(parsed);
            case "UPDATE":
                return handleUpdate(parsed);
            case "SEARCH":
                return handleSearch(parsed);
            default:
                return CommandResponse.builder()
                        .success(false)
                        .message("Unknown action.")
                        .parsed(parsed)
                        .build();
        }
    }

    private CommandResponse handleAdd(ParsedCommand parsed) {
        if (parsed.getItem() == null || parsed.getItem().isBlank()) {
            return CommandResponse.builder()
                    .success(false)
                    .message("Please specify an item to add.")
                    .parsed(parsed)
                    .build();
        }
        ShoppingItem item = itemService.addItem(
                parsed.getItem(),
                parsed.getQuantity(),
                parsed.getUnit(),
                parsed.getBrand()
        );
        String qtyStr = item.getQuantity() + (item.getUnit() != null ? " " + item.getUnit() : "");
        return CommandResponse.builder()
                .success(true)
                .message("Added " + qtyStr + " of " + item.getName() + " to your list.")
                .parsed(parsed)
                .item(item)
                .build();
    }

    private CommandResponse handleRemove(ParsedCommand parsed) {
        if (parsed.getItem() == null) {
            return CommandResponse.builder()
                    .success(false)
                    .message("Please specify an item to remove.")
                    .parsed(parsed)
                    .build();
        }
        Optional<ShoppingItem> removed = itemService.removeByName(parsed.getItem());
        if (removed.isPresent()) {
            return CommandResponse.builder()
                    .success(true)
                    .message("Removed " + parsed.getItem() + " from your list.")
                    .parsed(parsed)
                    .item(removed.get())
                    .build();
        }
        return CommandResponse.builder()
                .success(false)
                .message(parsed.getItem() + " is not in your shopping list.")
                .parsed(parsed)
                .build();
    }

    private CommandResponse handleUpdate(ParsedCommand parsed) {
        if (parsed.getItem() == null || parsed.getQuantity() == null) {
            return CommandResponse.builder()
                    .success(false)
                    .message("Please specify item and new quantity. E.g. 'Change milk quantity to 3'")
                    .parsed(parsed)
                    .build();
        }
        Optional<ShoppingItem> updated = itemService.updateQuantityByName(parsed.getItem(), parsed.getQuantity());
        if (updated.isPresent()) {
            return CommandResponse.builder()
                    .success(true)
                    .message("Updated " + parsed.getItem() + " quantity to " + parsed.getQuantity() + ".")
                    .parsed(parsed)
                    .item(updated.get())
                    .build();
        }
        return CommandResponse.builder()
                .success(false)
                .message(parsed.getItem() + " not found in your list.")
                .parsed(parsed)
                .build();
    }

    private CommandResponse handleSearch(ParsedCommand parsed) {
        List<Product> products = productService.search(
                parsed.getItem(),
                parsed.getBrand(),
                parsed.getMaxPrice(),
                parsed.isOrganic() ? true : null
        );
        String msg;
        if (products.isEmpty()) {
            msg = "No products found matching your search.";
        } else {
            msg = "Found " + products.size() + " product(s).";
        }
        return CommandResponse.builder()
                .success(true)
                .message(msg)
                .parsed(parsed)
                .products(products)
                .build();
    }
}
