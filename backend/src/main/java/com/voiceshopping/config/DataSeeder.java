package com.voiceshopping.config;

import com.voiceshopping.model.Product;
import com.voiceshopping.model.ShoppingHistory;
import com.voiceshopping.model.ShoppingItem;
import com.voiceshopping.repository.ProductRepository;
import com.voiceshopping.repository.ShoppingHistoryRepository;
import com.voiceshopping.repository.ShoppingItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final ShoppingHistoryRepository historyRepository;
    private final ShoppingItemRepository itemRepository;

    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) return;

        // Sample products
        List<Product> products = List.of(
                Product.builder().name("Organic Apples").brand("Farm Fresh").category("Produce").price(180.0).organic(true).available(true).unit("kg").build(),
                Product.builder().name("Apples").brand("Local").category("Produce").price(120.0).organic(false).available(true).unit("kg").build(),
                Product.builder().name("Toothpaste").brand("Colgate").category("Personal Care").price(95.0).organic(false).available(true).unit("pack").build(),
                Product.builder().name("Toothpaste").brand("Pepsodent").category("Personal Care").price(85.0).organic(false).available(true).unit("pack").build(),
                Product.builder().name("Herbal Toothpaste").brand("Patanjali").category("Personal Care").price(70.0).organic(true).available(true).unit("pack").build(),
                Product.builder().name("Nike Running Shoes").brand("Nike").category("Other").price(4500.0).organic(false).available(true).unit("pair").build(),
                Product.builder().name("Adidas Sneakers").brand("Adidas").category("Other").price(3800.0).organic(false).available(true).unit("pair").build(),
                Product.builder().name("Amul Milk").brand("Amul").category("Dairy").price(60.0).organic(false).available(true).unit("liter").build(),
                Product.builder().name("Organic Milk").brand("Farm Fresh").category("Dairy").price(85.0).organic(true).available(true).unit("liter").build(),
                Product.builder().name("Almond Milk").brand("Sofit").category("Dairy").price(140.0).organic(true).available(true).unit("liter").build(),
                Product.builder().name("Whole Wheat Bread").brand("Britannia").category("Bakery").price(45.0).organic(false).available(true).unit("pack").build(),
                Product.builder().name("White Bread").brand("Britannia").category("Bakery").price(35.0).organic(false).available(true).unit("pack").build(),
                Product.builder().name("Bottled Water").brand("Bisleri").category("Beverages").price(20.0).organic(false).available(true).unit("bottle").build(),
                Product.builder().name("Mineral Water").brand("Kinley").category("Beverages").price(18.0).organic(false).available(true).unit("bottle").build(),
                Product.builder().name("Mango").brand("Local").category("Produce").price(80.0).organic(false).available(true).unit("kg").build(),
                Product.builder().name("Watermelon").brand("Local").category("Produce").price(40.0).organic(false).available(true).unit("kg").build(),
                Product.builder().name("Oranges").brand("Local").category("Produce").price(90.0).organic(false).available(true).unit("kg").build(),
                Product.builder().name("Carrots").brand("Local").category("Produce").price(50.0).organic(false).available(true).unit("kg").build(),
                Product.builder().name("Spinach").brand("Local").category("Produce").price(30.0).organic(true).available(true).unit("bunch").build(),
                Product.builder().name("Butter").brand("Amul").category("Dairy").price(55.0).organic(false).available(true).unit("pack").build(),
                Product.builder().name("Sugar").brand("Madhur").category("Other").price(45.0).organic(false).available(true).unit("kg").build(),
                Product.builder().name("Jaggery").brand("Local").category("Other").price(60.0).organic(true).available(true).unit("kg").build()
        );
        productRepository.saveAll(products);

        // Sample shopping history (for smart suggestions)
        List<ShoppingHistory> history = List.of(
                ShoppingHistory.builder().itemName("Milk").category("Dairy").purchaseCount(12).lastPurchased(LocalDateTime.now().minusDays(3)).build(),
                ShoppingHistory.builder().itemName("Bread").category("Bakery").purchaseCount(8).lastPurchased(LocalDateTime.now().minusDays(5)).build(),
                ShoppingHistory.builder().itemName("Eggs").category("Dairy").purchaseCount(7).lastPurchased(LocalDateTime.now().minusDays(2)).build(),
                ShoppingHistory.builder().itemName("Rice").category("Other").purchaseCount(5).lastPurchased(LocalDateTime.now().minusDays(10)).build(),
                ShoppingHistory.builder().itemName("Toothpaste").category("Personal Care").purchaseCount(3).lastPurchased(LocalDateTime.now().minusDays(20)).build()
        );
        historyRepository.saveAll(history);

        // A few starter list items
        itemRepository.saveAll(List.of(
                ShoppingItem.builder().name("Milk").quantity(2).unit("liters").category("Dairy").purchased(false).build(),
                ShoppingItem.builder().name("Apples").quantity(1).unit("kg").category("Produce").purchased(false).build()
        ));
    }
}
