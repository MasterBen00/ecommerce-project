package com.beniamin.productservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class TestController {

    private static final Logger logger = LoggerFactory.getLogger(TestController.class);

    @GetMapping("/test")
    public Map<String, Object> test() {
        logger.info("Product service business operation started");
        
        // Business logic - product catalog and inventory management
        String productId = "prod-456";
        String productName = "Sample Product";
        Double price = 99.99;
        Integer stockQuantity = 150;
        String category = "Electronics";
        
        logger.info("Product catalog query initiated");
        logger.info("Product retrieved from database: ID={}, Name={}, Price={}, Stock={}, Category={}", 
                   productId, productName, price, stockQuantity, category);
        
        // Simulate additional business logic
        logger.info("Inventory check completed");
        logger.info("Product availability confirmed");
        logger.info("Price calculation applied");
        
        logger.info("Product service business operation completed");
        
        return Map.of(
            "service", "product-service",
            "message", "Product retrieved successfully",
            "productId", productId,
            "productName", productName,
            "price", price,
            "stockQuantity", stockQuantity,
            "category", category,
            "status", "available"
        );
    }

    @GetMapping("/test1")
    public Map<String, Object> test1() {
        logger.info("Product service dummy business operation started");
        return Map.of(
                "service", "product-service",
                "message", "Product retrieved successfully"
        );
    }
} 