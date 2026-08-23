package com.voiceshopping.controller;

import com.voiceshopping.model.Product;
import com.voiceshopping.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductService productService;

    @GetMapping("/search")
    public List<Product> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Boolean organic) {
        return productService.search(name, brand, maxPrice, organic);
    }

    @GetMapping
    public List<Product> getAll() {
        return productService.getAll();
    }
}
