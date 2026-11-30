package com.shopkart.repository;

import java.util.List;



import org.springframework.data.jpa.repository.JpaRepository;

import com.shopkart.entity.Product;


public interface ProductRepository extends JpaRepository<Product, Integer> {

    // Search products by category ID
    List<Product> findByCategory_CategoryId(int categoryId);

    // Search products by name
    List<Product> findByProductNameContainingIgnoreCase(String productName);
    
    // Find products within a price range
    List<Product> findByPriceBetween(double minPrice, double maxPrice);
    
 // Sort products by price: Low to High
    List<Product> findAllByOrderByPriceAsc();

    // Sort products by price: High to Low
    List<Product> findAllByOrderByPriceDesc();

}