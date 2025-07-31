package com.beniamin.productservice.service.impl;

import com.beniamin.productservice.dto.ProductDto;
import com.beniamin.productservice.dto.StockReductionDto;
import com.beniamin.productservice.entity.Product;
import com.beniamin.productservice.repository.ProductRepository;
import com.beniamin.productservice.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Override
    public List<ProductDto> getAllProducts() {
        log.info("Fetching all active products");
        List<Product> products = productRepository.findByActiveTrue();
        log.info("Found {} active products", products.size());
        return products.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public ProductDto getProductById(Long id) {
        log.info("Fetching product by ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        log.info("Product found: {}", product.getName());
        return convertToDto(product);
    }

    @Override
    public ProductDto getProductByCode(String productCode) {
        log.info("Fetching product by code: {}", productCode);
        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new RuntimeException("Product not found with code: " + productCode));
        log.info("Product found: {}", product.getName());
        return convertToDto(product);
    }

    @Override
    @Transactional
    public ProductDto createProduct(ProductDto productDto) {
        log.info("Creating new product: {}", productDto.getName());
        Product product = convertToEntity(productDto);
        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with ID: {}", savedProduct.getId());
        return convertToDto(savedProduct);
    }

    @Override
    @Transactional
    public ProductDto updateProduct(Long id, ProductDto productDto) {
        log.info("Updating product with ID: {}", id);
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        
        existingProduct.setName(productDto.getName());
        existingProduct.setDescription(productDto.getDescription());
        existingProduct.setPrice(productDto.getPrice());
        existingProduct.setStockQuantity(productDto.getStockQuantity());
        existingProduct.setCategory(productDto.getCategory());
        existingProduct.setBrand(productDto.getBrand());
        existingProduct.setActive(productDto.getActive());
        
        Product updatedProduct = productRepository.save(existingProduct);
        log.info("Product updated successfully: {}", updatedProduct.getName());
        return convertToDto(updatedProduct);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        log.info("Deleting product with ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        product.setActive(false);
        productRepository.save(product);
        log.info("Product deactivated successfully: {}", product.getName());
    }

    @Override
    @Transactional
    public boolean reduceStock(StockReductionDto stockReductionDto) {
        log.info("Reducing stock for product ID: {}, quantity: {}, order ID: {}", 
                stockReductionDto.getProductId(), stockReductionDto.getQuantity(), stockReductionDto.getOrderId());
        
        Product product = productRepository.findById(stockReductionDto.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + stockReductionDto.getProductId()));
        
        if (product.getStockQuantity() < stockReductionDto.getQuantity()) {
            log.warn("Insufficient stock for product: {}. Available: {}, Requested: {}", 
                    product.getName(), product.getStockQuantity(), stockReductionDto.getQuantity());
            return false;
        }
        
        int newStock = product.getStockQuantity() - stockReductionDto.getQuantity();
        product.setStockQuantity(newStock);
        productRepository.save(product);
        
        log.info("Stock reduced successfully for product: {}. New stock: {}", product.getName(), newStock);
        return true;
    }

    @Override
    public List<ProductDto> getProductsByCategory(String category) {
        log.info("Fetching products by category: {}", category);
        List<Product> products = productRepository.findByCategoryAndActiveTrue(category);
        log.info("Found {} products in category: {}", products.size(), category);
        return products.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private ProductDto convertToDto(Product product) {
        return new ProductDto(
                product.getId(),
                product.getProductCode(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getCategory(),
                product.getBrand(),
                product.getActive()
        );
    }

    private Product convertToEntity(ProductDto productDto) {
        Product product = new Product();
        product.setProductCode(productDto.getProductCode());
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setPrice(productDto.getPrice());
        product.setStockQuantity(productDto.getStockQuantity());
        product.setCategory(productDto.getCategory());
        product.setBrand(productDto.getBrand());
        product.setActive(productDto.getActive());
        return product;
    }
} 