package com.voiceshopping.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "shopping_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShoppingHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String itemName;

    private String category;

    private int purchaseCount = 1;

    private LocalDateTime lastPurchased;

    @PrePersist
    protected void onCreate() {
        if (lastPurchased == null) {
            lastPurchased = LocalDateTime.now();
        }
    }
}
