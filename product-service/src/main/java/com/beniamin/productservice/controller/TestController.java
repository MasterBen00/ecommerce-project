package com.beniamin.productservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@RestController
public class TestController {

    private static final Logger logger = LoggerFactory.getLogger(TestController.class);

    @Autowired
    private RestTemplate restTemplate;

    @Value("${order.service.url:http://localhost:8084}")
    private String orderServiceUrl;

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
        
        // Call order service to get order information
        Map<String, Object> orderData = null;
        try {
            logger.info("Fetching order information from order service");
            String orderServiceEndpoint = orderServiceUrl + "/test";
            logger.info("Calling order service at: {}", orderServiceEndpoint);
            ResponseEntity<Map> orderResponse = restTemplate.getForEntity(
                orderServiceEndpoint, 
                Map.class
            );
            orderData = orderResponse.getBody();
            logger.info("Order information retrieved successfully");
        } catch (Exception e) {
            logger.error("Error fetching order information: {}", e.getMessage());
        }
        
        logger.info("Product service business operation completed");
        
        return Map.of(
            "service", "product-service",
            "message", "Product retrieved successfully",
            "productId", productId,
            "productName", productName,
            "price", price,
            "stockQuantity", stockQuantity,
            "category", category,
            "status", "available",
            "orderData", orderData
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