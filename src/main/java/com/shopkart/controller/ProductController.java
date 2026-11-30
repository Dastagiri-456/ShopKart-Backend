
package com.shopkart.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import com.shopkart.dto.ProductResponse;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.shopkart.entity.Product;
import com.shopkart.service.ProductService;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ProductResponse saveProduct(
            @Valid @RequestBody Product product) {
        return productService.saveProduct(product);
    }

    // Search products by name
    @GetMapping("/search")
    public List<ProductResponse> searchProductsByName(
            @RequestParam String name) {
        return productService.searchProductsByName(name);
    }

    // Filter products by price range
    @GetMapping("/price")
    public List<ProductResponse> getProductsByPriceRange(
            @RequestParam double minPrice,
            @RequestParam double maxPrice) {
        return productService.getProductsByPriceRange(minPrice, maxPrice);
    }

    @GetMapping("/category/{categoryId}")
    public List<ProductResponse> getProductsByCategory(
            @PathVariable int categoryId) {
        return productService.getProductsByCategory(categoryId);
    }

    @GetMapping
    public List<ProductResponse> getAllProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")
    public ProductResponse getProductById(@PathVariable int id) {
        return productService.getProductById(id);
    }

    @DeleteMapping("/{id}")
    public String deleteProduct(@PathVariable int id) {
        productService.deleteProduct(id);
        return "Product deleted successfully";
    }

    @PutMapping("/{id}")
    public ProductResponse updateProduct(
            @PathVariable int id,
            @Valid @RequestBody Product product) {
        return productService.updateProduct(id, product);
    }

    // Sort products by price: Low to High
    @GetMapping("/sort/low-to-high")
    public List<ProductResponse> getProductsLowToHigh() {
        return productService.getProductsLowToHigh();
    }

    // Sort products by price: High to Low
    @GetMapping("/sort/high-to-low")
    public List<ProductResponse> getProductsHighToLow() {
        return productService.getProductsHighToLow();
    }

    // Get products with sorting and pagination
    @GetMapping("/page")
    public Page<ProductResponse> getProductsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "productId") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return productService.getProductsWithPagination(
                page, size, sortBy, direction);
    }
}
