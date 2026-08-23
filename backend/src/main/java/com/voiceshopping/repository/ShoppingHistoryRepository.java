package com.voiceshopping.repository;

import com.voiceshopping.model.ShoppingHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShoppingHistoryRepository extends JpaRepository<ShoppingHistory, Long> {
    Optional<ShoppingHistory> findByItemNameIgnoreCase(String itemName);
    List<ShoppingHistory> findTop5ByOrderByPurchaseCountDesc();
}
