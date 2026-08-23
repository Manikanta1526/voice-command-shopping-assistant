package com.voiceshopping.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParsedCommand {
    private String action;      // ADD, REMOVE, UPDATE, SEARCH
    private String item;
    private Integer quantity;
    private String unit;
    private String brand;
    private Double maxPrice;
    private boolean organic;
    private String originalText;
}
