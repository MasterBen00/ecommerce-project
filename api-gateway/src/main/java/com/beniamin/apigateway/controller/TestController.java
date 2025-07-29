package com.beniamin.apigateway.controller;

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

    @Value("${user.service.url:http://localhost:8081}")
    private String userServiceUrl;

    @Value("${product.service.url:http://localhost:8082}")
    private String productServiceUrl;

    @GetMapping("/test")
    public Map<String, Object> test() {
        logger.info("API Gateway business operation started");
        
        // Business logic - route request to appropriate services
        logger.info("Routing request to user and product services");
        
        Map<String, Object> userData = null;
        Map<String, Object> productData = null;

        // Call user-service (trace ID automatically propagated)
        try {
            String userServiceEndpoint = userServiceUrl + "/test";
            logger.info("Calling user service at: {}", userServiceEndpoint);
            ResponseEntity<Map> userResponse = restTemplate.getForEntity(
                userServiceEndpoint, 
                Map.class
            );
            userData = userResponse.getBody();
            logger.info("User service call completed successfully");
        } catch (Exception e) {
            logger.error("Error calling user service: {}", e.getMessage());
        }

        // Call product-service (trace ID automatically propagated)
        try {
            String productServiceEndpoint = productServiceUrl + "/test";
            logger.info("Calling product service at: {}", productServiceEndpoint);
            ResponseEntity<Map> productResponse = restTemplate.getForEntity(
                productServiceEndpoint, 
                Map.class
            );
            productData = productResponse.getBody();
            logger.info("Product service call completed successfully");
        } catch (Exception e) {
            logger.error("Error calling product service: {}", e.getMessage());
        }

        logger.info("API Gateway business operation completed");
        
        return Map.of(
            "service", "api-gateway",
            "message", "Request processed successfully",
            "userData", userData,
            "productData", productData
        );
    }
} 