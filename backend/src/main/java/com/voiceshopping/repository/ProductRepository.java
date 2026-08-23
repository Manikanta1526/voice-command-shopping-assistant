package com.voiceshopping.repository;

import com.voiceshopping.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT p FROM Product p WHERE " +
           "(:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:brand IS NULL OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :brand, '%'))) AND " +
           "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
           "(:organic IS NULL OR p.organic = :organic) AND " +
           "p.available = true")
    List<Product> search(@Param("name") String name,
                         @Param("brand") String brand,
                         @Param("maxPrice") Double maxPrice,
                         @Param("organic") Boolean organic);
}
