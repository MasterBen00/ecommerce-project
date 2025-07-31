package com.beniamin.productservice.service;

import com.beniamin.productservice.dto.ProductDto;
import com.beniamin.productservice.dto.StockReductionDto;

import java.util.List;

public interface ProductService {
    
    List<ProductDto> getAllProducts();
    
    ProductDto getProductById(Long id);
    
    ProductDto getProductByCode(String productCode);
    
    ProductDto createProduct(ProductDto productDto);
    
    ProductDto updateProduct(Long id, ProductDto productDto);
    
    void deleteProduct(Long id);
    
    boolean reduceStock(StockReductionDto stockReductionDto);
    
    List<ProductDto> getProductsByCategory(String category);
} 