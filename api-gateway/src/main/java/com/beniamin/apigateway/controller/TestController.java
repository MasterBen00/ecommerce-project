package com.beniamin.apigateway.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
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

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        logger.info("Health check requested");

        Map<String, Object> healthStatus = new HashMap<>();
        healthStatus.put("status", "healthy");
        healthStatus.put("service", "api-gateway");
        healthStatus.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(healthStatus);
    }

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

    @GetMapping("/mask")
    public ResponseEntity<String> generateSampleLogs() {
        for (int i = 1; i <= 7; i++) {
            String username = "user" + i;
            String email = "user" + i + "@example.com";
            String phone = "0171122334" + i;

            String message = String.format("Log %d - username=%s, email=%s, phone=%s", i, username, email, phone);
            logger.info(message);
        }

        return ResponseEntity.ok("7 test logs generated");
    }

    @PostMapping("/login")
    public ResponseEntity<String> loginUser(@RequestBody Map<String, String> user) {
        String username = user.get("usernameOrEmail");
        String password = user.get("password");

        String userServiceEndpoint = userServiceUrl + "/api/auth/login";

        logger.info("Authenticating user: {}", username);
        logger.info("Calling user service at: {}", userServiceEndpoint);

        ResponseEntity<Map> userResponse = restTemplate.postForEntity(
                userServiceEndpoint,
                user,
                Map.class
        );

        String accessToken = (String) userResponse.getBody().get("accessToken");


        return ResponseEntity.ok(accessToken);
    }
} 