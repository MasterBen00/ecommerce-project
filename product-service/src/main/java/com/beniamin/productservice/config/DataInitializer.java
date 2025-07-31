package com.beniamin.productservice.config;

import com.beniamin.productservice.entity.Product;
import com.beniamin.productservice.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;

@Component
@Slf4j
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private ProductRepository productRepository;

    @Override
    public void run(String... args) throws Exception {
        log.info("Initializing product data...");
        
        // Check if products already exist
        if (productRepository.count() == 0) {
            log.info("No products found, creating sample products...");
            
            Product product1 = new Product();
            product1.setProductCode("PROD-001");
            product1.setName("iPhone 15 Pro");
            product1.setDescription("Latest iPhone with advanced camera system and A17 Pro chip");
            product1.setPrice(new BigDecimal("999.99"));
            product1.setStockQuantity(50);
            product1.setCategory("Electronics");
            product1.setBrand("Apple");
            product1.setActive(true);
            
            Product product2 = new Product();
            product2.setProductCode("PROD-002");
            product2.setName("Samsung Galaxy S24");
            product2.setDescription("Premium Android smartphone with AI features");
            product2.setPrice(new BigDecimal("899.99"));
            product2.setStockQuantity(75);
            product2.setCategory("Electronics");
            product2.setBrand("Samsung");
            product2.setActive(true);
            
            Product product3 = new Product();
            product3.setProductCode("PROD-003");
            product3.setName("MacBook Pro 14");
            product3.setDescription("Professional laptop with M3 chip for developers and creators");
            product3.setPrice(new BigDecimal("1999.99"));
            product3.setStockQuantity(25);
            product3.setCategory("Electronics");
            product3.setBrand("Apple");
            product3.setActive(true);
            
            Product product4 = new Product();
            product4.setProductCode("PROD-004");
            product4.setName("Nike Air Max 270");
            product4.setDescription("Comfortable running shoes with Air Max technology");
            product4.setPrice(new BigDecimal("129.99"));
            product4.setStockQuantity(100);
            product4.setCategory("Sports");
            product4.setBrand("Nike");
            product4.setActive(true);
            
            Product product5 = new Product();
            product5.setProductCode("PROD-005");
            product5.setName("Sony WH-1000XM5");
            product5.setDescription("Premium noise-cancelling wireless headphones");
            product5.setPrice(new BigDecimal("349.99"));
            product5.setStockQuantity(30);
            product5.setCategory("Electronics");
            product5.setBrand("Sony");
            product5.setActive(true);
            
            productRepository.saveAll(Arrays.asList(product1, product2, product3, product4, product5));
            
            log.info("Sample products created successfully. Total products: {}", productRepository.count());
        } else {
            log.info("Products already exist. Total products: {}", productRepository.count());
        }
    }
} 