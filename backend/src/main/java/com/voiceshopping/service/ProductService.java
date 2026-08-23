package com.voiceshopping.service;

import com.voiceshopping.model.Product;
import com.voiceshopping.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public List<Product> search(String name, String brand, Double maxPrice, Boolean organic) {
        return productRepository.search(
                name != null && !name.isBlank() ? name : null,
                brand != null && !brand.isBlank() ? brand : null,
                maxPrice,
                organic
        );
    }

    public List<Product> getAll() {
        return productRepository.findAll();
    }
}
