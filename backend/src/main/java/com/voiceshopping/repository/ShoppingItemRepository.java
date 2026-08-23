package com.voiceshopping.repository;

import com.voiceshopping.model.ShoppingItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShoppingItemRepository extends JpaRepository<ShoppingItem, Long> {
    List<ShoppingItem> findByPurchasedFalseOrderByCategoryAscCreatedAtDesc();
    List<ShoppingItem> findAllByOrderByCategoryAscCreatedAtDesc();
    Optional<ShoppingItem> findByNameIgnoreCaseAndPurchasedFalse(String name);
    List<ShoppingItem> findByNameContainingIgnoreCase(String name);
}
