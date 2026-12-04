package com.ecommapp.productservice;

import com.ecommapp.productservice.Model.Category;
import com.ecommapp.productservice.Model.Product;
import com.ecommapp.productservice.Repository.CategoryRepository;
import com.ecommapp.productservice.Repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Bean
    public CommandLineRunner initCategories(){

        return args -> {
            List<String> categories = List.of(
                    "Smartphone",
                    "Laptop",
                    "Tablet",
                    "Smart TV",
                    "Smartwatch",
                    "Accessory"
            );

            for (String name : categories){
                if (!categoryRepository.existsByNameIgnoreCase(name)){
                    Category category = new Category();

                    category.setName(name);
                    category.setActive(true);
                    category.setCreatedAt(Instant.now());
                    category.setUpdatedAt(Instant.now());

                    categoryRepository.save(category);
                }
            }

            List<Product> products = List.of(
                    createProduct(
                            "Samsung Galaxy S25",
                            "Samsung flagship smartphone with 256GB storage",
                            "899.99",
                            findCategory("Smartphone").getId(),
                            "https://example.com/galaxy-s25.jpg"
                    ),
                    createProduct(
                            "iPhone 16 Pro",
                            "Apple smartphone with advanced camera system",
                            "1199.99",
                            findCategory("Smartphone").getId(),
                            "https://example.com/iphone-16-pro.jpg"
                    ),
                    createProduct(
                            "Xiaomi Redmi Note 14",
                            "Affordable smartphone with AMOLED display",
                            "249.99",
                            findCategory("Smartphone").getId(),
                            "https://example.com/redmi-note-14.jpg"
                    ),

                    createProduct(
                            "MacBook Air M4",
                            "Apple laptop with M4 chip and 16GB RAM",
                            "1299.99",
                            findCategory("Laptop").getId(),
                            "https://example.com/macbook-air.jpg"
                    ),

                    createProduct(
                            "Dell XPS 15",
                            "High-performance laptop for professionals",
                            "1499.99",
                            findCategory("Laptop").getId(),
                            "https://example.com/dell-xps.jpg"
                    ),

                    createProduct(
                            "iPad Air",
                            "Apple tablet with powerful performance",
                            "699.99",
                            findCategory("Tablet").getId(),
                            "https://example.com/ipad-air.jpg"
                    ),

                    createProduct(
                            "Samsung Galaxy Tab S10",
                            "Android tablet with AMOLED display",
                            "649.99",
                            findCategory("Tablet").getId(),
                            "https://example.com/galaxy-tab.jpg"
                    ),

                    createProduct(
                            "LG OLED Smart TV",
                            "55-inch OLED 4K Smart TV",
                            "1099.99",
                            findCategory("Smart TV").getId(),
                            "https://example.com/lg-oled.jpg"
                    ),

                    createProduct(
                            "Samsung Smart TV 4K",
                            "65-inch 4K UHD Smart TV",
                            "899.99",
                            findCategory("Smart TV").getId(),
                            "https://example.com/samsung-tv.jpg"
                    ),

                    createProduct(
                            "Apple Watch Series 10",
                            "Smartwatch with health and fitness features",
                            "399.99",
                            findCategory("Smartwatch").getId(),
                            "https://example.com/apple-watch.jpg"
                    ),

                    createProduct(
                            "Samsung Galaxy Watch 7",
                            "Samsung smartwatch with advanced fitness tracking",
                            "299.99",
                            findCategory("Smartwatch").getId(),
                            "https://example.com/galaxy-watch.jpg"
                    ),

                    createProduct(
                            "Sony WH-1000XM5",
                            "Wireless noise-cancelling headphones",
                            "349.99",
                            findCategory("Accessory").getId(),
                            "https://example.com/sony-headphones.jpg"
                    ),

                    createProduct(
                            "Logitech MX Master 3S",
                            "Wireless ergonomic computer mouse",
                            "99.99",
                            findCategory("Accessory").getId(),
                            "https://example.com/logitech-mouse.jpg"
                    ),

                    createProduct(
                            "Samsung 990 PRO SSD",
                            "2TB NVMe internal SSD",
                            "179.99",
                            findCategory("Accessory").getId(),
                            "https://example.com/samsung-ssd.jpg"
                    )
            );

            for (Product product : products){
                if (!productRepository.existsByNameIgnoreCase(product.getName()))
                    productRepository.save(product);
            }

        };
    }

    private Category findCategory(String name){
        return categoryRepository.findAllByOrderByNameAsc()
                .stream()
                .filter(category -> category.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Category not found : "+name));
    }

    private Product createProduct(String name, String description, String price, String categoryId, String imageUrl){
        Product product = new Product();

        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setCategoryId(categoryId);
        product.setImageUrl(imageUrl);
        product.setActive(true);
        product.setCreatedAt(Instant.now());
        product.setUpdatedAt(Instant.now());

        return product;
    }
}
