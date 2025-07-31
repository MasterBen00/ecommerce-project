package com.beniamin.productservice.controller;

import com.beniamin.productservice.dto.ProductDto;
import com.beniamin.productservice.dto.StockReductionDto;
import com.beniamin.productservice.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@Slf4j
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public ResponseEntity<List<ProductDto>> getAllProducts() {
        log.info("Received request to get all products");
        List<ProductDto> products = productService.getAllProducts();
        log.info("Returning {} products", products.size());
        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long id) {
        log.info("Received request to get product by ID: {}", id);
        ProductDto product = productService.getProductById(id);
        log.info("Returning product: {}", product.getName());
        return ResponseEntity.ok(product);
    }

    @GetMapping("/code/{productCode}")
    public ResponseEntity<ProductDto> getProductByCode(@PathVariable String productCode) {
        log.info("Received request to get product by code: {}", productCode);
        ProductDto product = productService.getProductByCode(productCode);
        log.info("Returning product: {}", product.getName());
        return ResponseEntity.ok(product);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<ProductDto>> getProductsByCategory(@PathVariable String category) {
        log.info("Received request to get products by category: {}", category);
        List<ProductDto> products = productService.getProductsByCategory(category);
        log.info("Returning {} products for category: {}", products.size(), category);
        return ResponseEntity.ok(products);
    }

    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@RequestBody ProductDto productDto) {
        log.info("Received request to create product: {}", productDto.getName());
        ProductDto createdProduct = productService.createProduct(productDto);
        log.info("Product created successfully with ID: {}", createdProduct.getId());
        return ResponseEntity.ok(createdProduct);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable Long id, @RequestBody ProductDto productDto) {
        log.info("Received request to update product with ID: {}", id);
        ProductDto updatedProduct = productService.updateProduct(id, productDto);
        log.info("Product updated successfully: {}", updatedProduct.getName());
        return ResponseEntity.ok(updatedProduct);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        log.info("Received request to delete product with ID: {}", id);
        productService.deleteProduct(id);
        log.info("Product deleted successfully");
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reduce")
    public ResponseEntity<Boolean> reduceStock(@PathVariable Long id, @RequestBody StockReductionDto stockReductionDto) {
        log.info("Received request to reduce stock for product ID: {}", id);
        stockReductionDto.setProductId(id);
        boolean success = productService.reduceStock(stockReductionDto);
        if (success) {
            log.info("Stock reduced successfully for product ID: {}", id);
            return ResponseEntity.ok(true);
        } else {
            log.warn("Failed to reduce stock for product ID: {}", id);
            return ResponseEntity.ok(false);
        }
    }
} 