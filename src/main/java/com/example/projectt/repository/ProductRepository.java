package com.example.projectt.repository;

import com.example.projectt.dto.CategoryStats;
import com.example.projectt.model.Product;
import com.example.projectt.model.ProductCategory;

import java.util.List;
import java.util.Optional;

/** CRUD operations for products of every category. */
public interface ProductRepository {
    List<Product> findAll();
    Optional<Product> findById(String id);
    boolean existsById(String id);
    void insert(Product product);
    void update(Product product);
    boolean deleteById(String id);
    boolean isUsedInOrders(String id);
    CategoryStats getPriceStats(ProductCategory category);
}
