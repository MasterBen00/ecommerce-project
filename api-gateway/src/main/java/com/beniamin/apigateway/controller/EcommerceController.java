package com.beniamin.apigateway.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/ecommerce")
@Slf4j
public class EcommerceController {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${user.service.url:http://localhost:8081}")
    private String userServiceUrl;

    @Value("${product.service.url:http://localhost:8082}")
    private String productServiceUrl;

    @Value("${order.service.url:http://localhost:8084}")
    private String orderServiceUrl;

    @GetMapping("/products")
    public ResponseEntity<?> getProducts(@RequestHeader("Authorization") String authHeader) {
        log.info("Received request to get products");

        try {
            // Get user info from user service
            Map<String, Object> userInfo = getUserInfoFromToken(authHeader);
            log.info("User authenticated: {}", userInfo.get("username"));

            // Forward request to product service with user info
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", authHeader);
            headers.set("X-User-Id", userInfo.get("id").toString());
            headers.set("X-Username", userInfo.get("username").toString());

            String productServiceEndpoint = productServiceUrl + "/api/products";
            log.info("Calling product service at: {}", productServiceEndpoint);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Object[]> response = restTemplate.exchange(
                    productServiceEndpoint,
                    HttpMethod.GET,
                    entity,
                    Object[].class
            );

            log.info("Products retrieved successfully");
            return ResponseEntity.ok(response.getBody());

        } catch (Exception e) {
            log.error("Error getting products: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to get products: " + e.getMessage()));
        }
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<?> getProductById(@PathVariable Long id,
                                            @RequestHeader("Authorization") String authHeader) {
        log.info("Received request to get product by ID: {}", id);

        try {
            // Get user info from user service
            Map<String, Object> userInfo = getUserInfoFromToken(authHeader);
            log.info("User authenticated: {}", userInfo.get("username"));

            // Forward request to product service
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", authHeader);
            headers.set("X-User-Id", userInfo.get("id").toString());
            headers.set("X-Username", userInfo.get("username").toString());

            String productServiceEndpoint = productServiceUrl + "/api/products/" + id;
            log.info("Calling product service at: {}", productServiceEndpoint);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Object> response = restTemplate.exchange(
                    productServiceEndpoint,
                    HttpMethod.GET,
                    entity,
                    Object.class
            );

            log.info("Product retrieved successfully");
            return ResponseEntity.ok(response.getBody());

        } catch (Exception e) {
            log.error("Error getting product: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to get product: " + e.getMessage()));
        }
    }

    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@RequestBody Map<String, Object> checkoutRequest,
                                      @RequestParam(value = "fail", required = false) Boolean makeItFailQueryParam,
                                      @RequestHeader("Authorization") String authHeader) {
        log.info("Received checkout request");

        boolean makeItFail = makeItFailQueryParam != null && makeItFailQueryParam;
        try {
            // Get user info from user service
            Map<String, Object> userInfo = getUserInfoFromToken(authHeader);
            log.info("User authenticated: {}", userInfo.get("username"));

            Long productId = Long.parseLong(checkoutRequest.get("product_id").toString());
            Integer quantity = Integer.parseInt(checkoutRequest.get("quantity").toString());

            log.info("Processing checkout for product: {}, quantity: {}", productId, quantity);

            // Forward request to order service for checkout
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", authHeader);
            headers.set("X-User-Id", userInfo.get("id").toString());
            headers.set("X-Username", userInfo.get("username").toString());
            headers.setContentType(MediaType.APPLICATION_JSON);

            String orderServiceEndpoint = orderServiceUrl + "/api/orders/checkout";
            log.info("Calling order service checkout at: {}", orderServiceEndpoint);

            Map<String, Object> orderRequest = new HashMap<>();
            orderRequest.put("product_id", productId);
            orderRequest.put("quantity", quantity);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(orderRequest, headers);
            String urlWithParam = orderServiceEndpoint + "?fail=" + makeItFail;
            ResponseEntity<Map> response = restTemplate.exchange(
                    urlWithParam,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            log.info("Checkout completed successfully");
            return ResponseEntity.ok(response.getBody());

        } catch (Exception e) {
            log.error("Error in checkout: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Checkout failed: " + e.getMessage()));
        }
    }

    @PostMapping("/checkout-withoutpayment")
    public ResponseEntity<?> checkoutWithoutPayment(@RequestBody Map<String, Object> checkoutRequest,
                                                   @RequestParam(value = "fail", required = false) Boolean makeItFailQueryParam,
                                                   @RequestHeader("Authorization") String authHeader) {
        log.info("Received checkout request");

        boolean makeItFail = makeItFailQueryParam != null && makeItFailQueryParam;
        try {
            // Get user info from user service
            Map<String, Object> userInfo = getUserInfoFromToken(authHeader);
            log.info("User authenticated: {}", userInfo.get("username"));

            Long productId = Long.parseLong(checkoutRequest.get("product_id").toString());
            Integer quantity = Integer.parseInt(checkoutRequest.get("quantity").toString());

            log.info("Processing checkout for product: {}, quantity: {}", productId, quantity);

            // Forward request to order service for checkout
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", authHeader);
            headers.set("X-User-Id", userInfo.get("id").toString());
            headers.set("X-Username", userInfo.get("username").toString());
            headers.setContentType(MediaType.APPLICATION_JSON);

            String orderServiceEndpoint = orderServiceUrl + "/api/orders/checkout-withoutpayment";
            log.info("Calling order service checkout at: {}", orderServiceEndpoint);

            Map<String, Object> orderRequest = new HashMap<>();
            orderRequest.put("product_id", productId);
            orderRequest.put("quantity", quantity);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(orderRequest, headers);
            String urlWithParam = orderServiceEndpoint + "?fail=" + makeItFail;
            ResponseEntity<Map> response = restTemplate.exchange(
                    urlWithParam,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            log.info("Checkout completed successfully");
            return ResponseEntity.ok(response.getBody());

        } catch (Exception e) {
            log.error("Error in checkout: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Checkout failed: " + e.getMessage()));
        }
    }

    private Map<String, Object> getUserInfoFromToken(String authHeader) {
        String userServiceEndpoint = userServiceUrl + "/api/auth/me";

        log.info("Getting user info from: {}", userServiceEndpoint);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                userServiceEndpoint,
                HttpMethod.GET,
                entity,
                Map.class
        );

        return response.getBody();
    }
} 