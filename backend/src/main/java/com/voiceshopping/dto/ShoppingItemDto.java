package com.voiceshopping.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShoppingItemDto {
    private Long id;
    private String name;
    private Integer quantity;
    private String unit;
    private String brand;
    private String category;
    private boolean purchased;
}
