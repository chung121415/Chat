package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.ProductDetail;
import com.example.webthoitrang.Service.ProductDetailService;
import com.example.webthoitrang.Service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/product-detail-list")
public class ProductDetailController {

    @Autowired
    private ProductDetailService service;

    @Autowired
    private ProductService productService;

    
    @GetMapping()
    public List<ProductDetail> getAllProductDetails() {
        return service.getAll();
    }

    
    @GetMapping("/{id}")
    public ResponseEntity<ProductDetail> getProductDetailById(@PathVariable Integer id) {
        ProductDetail productDetail = service.getById(id);
        if (productDetail != null) {
            return ResponseEntity.ok(productDetail);
        }
        return ResponseEntity.notFound().build();
    }

    

    
    @PostMapping()
    public ResponseEntity<ProductDetail> createProductDetail(@RequestBody ProductDetail productDetail) {
        try {
            
            if (productDetail.getStatus() == null) {
                productDetail.setStatus(1);
            }
            productDetail.setCreateDate(new Date());

            
            ProductDetail savedDetail = service.save(productDetail);
            return ResponseEntity.ok(savedDetail);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    
    @GetMapping("/product/{productId}")
    public List<ProductDetail> getProductDetailsByProductId(@PathVariable Integer productId) {
        return service.getByProductId(productId);
    }

    
    @PostMapping("/batch-create")
    public ResponseEntity<List<ProductDetail>> createMultipleProductDetails(@RequestBody List<ProductDetail> productDetails) {
        try {
            for (ProductDetail detail : productDetails) {
                if (detail.getStatus() == null) {
                    detail.setStatus(1);
                }
                detail.setCreateDate(new Date());
            }
            List<ProductDetail> savedDetails = service.saveAll(productDetails);
            return ResponseEntity.ok(savedDetails);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    
    @PutMapping("/{id}")
    public ResponseEntity<ProductDetail> updateProductDetail(@PathVariable Integer id, @RequestBody ProductDetail productDetails) {
        ProductDetail existingProductDetail = service.getById(id);
        if (existingProductDetail != null) {
            existingProductDetail.setPrice(productDetails.getPrice());
            existingProductDetail.setQuantity(productDetails.getQuantity());
            existingProductDetail.setStatus(productDetails.getStatus());
            existingProductDetail.setColor(productDetails.getColor());
            existingProductDetail.setSize(productDetails.getSize());
            existingProductDetail.setUpdateDate(new Date());

            ProductDetail updatedDetail = service.save(existingProductDetail);
            return ResponseEntity.ok(updatedDetail);
        }
        return ResponseEntity.notFound().build();
    }
    
    
    @PutMapping("/delete/{id}")
    public ResponseEntity<Void> softDeleteProductDetail(@PathVariable Integer id) {
        ProductDetail detailToDelete = service.getById(id);
        if (detailToDelete != null) {
            service.softDelete(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}

