package com.voiceshopping.dto;

import com.voiceshopping.model.ShoppingItem;
import com.voiceshopping.model.Product;
import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommandResponse {
    private boolean success;
    private String message;
    private ParsedCommand parsed;
    private ShoppingItem item;
    private List<Product> products;
}
