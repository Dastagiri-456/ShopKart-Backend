
package com.shopkart.service;

import com.shopkart.entity.Category;
import com.shopkart.entity.Product;
import com.shopkart.dto.ProductResponse;
import com.shopkart.repository.ProductRepository;
import com.shopkart.repository.CategoryRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    // Save product
    public ProductResponse saveProduct(Product product) {

        if (product.getCategory() != null) {

            int categoryId = product.getCategory().getCategoryId();

            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Category not found with ID: " + categoryId
                    ));

            product.setCategory(category);
        }

        Product savedProduct = productRepository.save(product);

        return convertToResponse(savedProduct);
    }

    // Get all products
    public List<ProductResponse> getAllProducts() {

        List<Product> products = productRepository.findAll();

        return products.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Get product by ID
    public ProductResponse getProductById(int id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found with ID: " + id
                ));

        return convertToResponse(product);
    }

    // Get products with sorting and pagination
    public Page<ProductResponse> getProductsWithPagination(
            int page, int size, String sortBy, String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> products = productRepository.findAll(pageable);

        return products.map(this::convertToResponse);
    }

    // Update product
    public ProductResponse updateProduct(int id, Product product) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found with ID: " + id
                ));

        existingProduct.setProductName(product.getProductName());
        existingProduct.setBrand(product.getBrand());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setStock(product.getStock());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setImageUrl(product.getImageUrl());

        if (product.getCategory() != null) {

            int categoryId = product.getCategory().getCategoryId();

            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Category not found with ID: " + categoryId
                    ));

            existingProduct.setCategory(category);
        }

        Product updatedProduct = productRepository.save(existingProduct);

        return convertToResponse(updatedProduct);
    }

    // Delete product
    public void deleteProduct(int id) {

        if (!productRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product not found with ID: " + id
            );
        }

        productRepository.deleteById(id);
    }

    // Get products by category ID
    public List<ProductResponse> getProductsByCategory(int categoryId) {

        List<Product> products =
                productRepository.findByCategory_CategoryId(categoryId);

        return products.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Search products by name
    public List<ProductResponse> searchProductsByName(String productName) {

        List<Product> products =
                productRepository.findByProductNameContainingIgnoreCase(productName);

        return products.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Get products by price range
    public List<ProductResponse> getProductsByPriceRange(
            double minPrice, double maxPrice) {

        List<Product> products =
                productRepository.findByPriceBetween(minPrice, maxPrice);

        return products.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Sort products by price: Low to High
    public List<ProductResponse> getProductsLowToHigh() {

        List<Product> products =
                productRepository.findAllByOrderByPriceAsc();

        return products.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Sort products by price: High to Low
    public List<ProductResponse> getProductsHighToLow() {

        List<Product> products =
                productRepository.findAllByOrderByPriceDesc();

        return products.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Convert Product entity to ProductResponse
    private ProductResponse convertToResponse(Product product) {

        ProductResponse response = new ProductResponse();

        response.setProductId(product.getProductId());
        response.setProductName(product.getProductName());
        response.setBrand(product.getBrand());
        response.setPrice(product.getPrice());
        response.setStock(product.getStock());
        response.setDescription(product.getDescription());
        response.setImageUrl(product.getImageUrl());

        Category category = product.getCategory();

        if (category != null) {
            response.setCategoryId(category.getCategoryId());
            response.setCategoryName(category.getCategoryName());
        }

        return response;
    }
}
