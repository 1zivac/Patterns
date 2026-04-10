package com.ordermanagement.patterns.structural.proxy;

import com.ordermanagement.model.Product;

import java.util.List;

// PATTERN: Proxy (Pattern 10)
public interface IProductRepository {
    Product findById(Long id);
    List<Product> findAll();
    List<Product> findByCategory(String category);
}
