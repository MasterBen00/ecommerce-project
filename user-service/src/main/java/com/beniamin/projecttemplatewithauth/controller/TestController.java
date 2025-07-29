package com.beniamin.projecttemplatewithauth.controller;

import jakarta.annotation.security.PermitAll;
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

    @Value("${product.service.url:http://product-service:8082}")
    private String productServiceUrl;

    @PermitAll
    @GetMapping("/test")
    public Map<String, Object> test() {
        logger.info("User service business operation started");

        // Business logic - user authentication and profile retrieval
        String userId = "user-123";
        String userRole = "USER";
        String email = "user@example.com";

        logger.info("User authentication process initiated");
        logger.info("User authenticated successfully: ID={}, Role={}, Email={}", userId, userRole, email);

        // Simulate additional business logic
        logger.info("User profile data retrieved from database");
        logger.info("User permissions validated");

        // Business operation - get user's recommended products
        logger.info("Fetching user's recommended products from product service");
        Map<String, Object> productData = null;
        try {
            String productServiceEndpoint = productServiceUrl + "/test";
            logger.info("Calling product service at: {}", productServiceEndpoint);
            ResponseEntity<Map> productResponse = restTemplate.getForEntity(
                    productServiceEndpoint,
                    Map.class
            );
            productData = productResponse.getBody();
            logger.info("User's recommended products retrieved successfully");
        } catch (Exception e) {
            logger.error("Error fetching user's recommended products: {}", e.getMessage());
        }

        logger.info("User service business operation completed");

        return Map.of(
                "service", "user-service",
                "message", "User authentication successful",
                "userId", userId,
                "userRole", userRole,
                "email", email,
                "status", "authenticated",
                "recommendedProducts", productData
        );
    }

    @PermitAll
    @GetMapping("/userdata")
    public Map<String, Object> getUserData() {
        logger.info("User data retrieval operation started");

        // Business logic - user profile and preferences
        String userId = "user-456";
        String username = "john_doe";
        String email = "john.doe@example.com";
        String firstName = "John";
        String lastName = "Doe";
        String phone = "+1-555-0123";
        String address = "123 Main St, City, State 12345";
        String membershipLevel = "GOLD";
        Double creditLimit = 5000.00;

        logger.info("User profile data retrieved: ID={}, Username={}, Email={}", userId, username, email);
        logger.info("User preferences loaded");
        logger.info("User credit information validated");

        logger.info("User data retrieval operation completed");

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("service", "user-service");
        result.put("message", "User data retrieved successfully");
        result.put("userId", userId);
        result.put("username", username);
        result.put("email", email);
        result.put("firstName", firstName);
        result.put("lastName", lastName);
        result.put("phone", phone);
        result.put("address", address);
        result.put("membershipLevel", membershipLevel);
        result.put("creditLimit", creditLimit);
        result.put("status", "active");

        return result;
    }
}

