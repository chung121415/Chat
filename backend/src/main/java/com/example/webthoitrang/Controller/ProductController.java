package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.Product;
import com.example.webthoitrang.Service.ProductService;
import com.example.webthoitrang.Service.ProductReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/product-list")
public class ProductController {

    @Autowired
    private ProductService service;

    @Autowired
    private ProductReviewService reviewService; 

    @GetMapping()
    public List<Product> getAllProducts() {
        return service.getAllProductsWithTotalQuantity();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Integer id) {
        Product product = service.getById(id);
        if (product != null) {
            return ResponseEntity.ok(product);
        }
        return ResponseEntity.notFound().build();
    }

    
    @GetMapping("/{id}/reviews")
    public ResponseEntity<Map<String, Object>> getProductReviews(@PathVariable Integer id) {
        try {
            
            Map<String, Object> responseData = reviewService.getReviewsAndStatsByProductId(id);
            return ResponseEntity.ok(responseData);
        } catch (Exception e) {
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Lỗi khi tải đánh giá sản phẩm.");
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        if (product.getStatus() == null) {
            product.setStatus(1);
        }
        return service.save(product);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Integer id, @RequestBody Product productDetails) {
        if (service.getById(id) == null) {
            return ResponseEntity.notFound().build();
        }
        productDetails.setId(id);
        Product savedProduct = service.save(productDetails);
        return ResponseEntity.ok(savedProduct);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}