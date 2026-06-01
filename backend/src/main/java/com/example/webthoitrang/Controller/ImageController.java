package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.Image;
import com.example.webthoitrang.Service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.webthoitrang.Entity.ProductDetail;
import com.example.webthoitrang.Service.ProductDetailService;
import org.springframework.http.HttpStatus;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/image-list")
public class ImageController {
    @Autowired
    private ImageService service;

    @Autowired
    private ProductDetailService productDetailService;

    @GetMapping()
    public List<Image> getAllImages() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Image> getImageById(@PathVariable Integer id) {
        Image image = service.getById(id);
        if (image != null) {
            return ResponseEntity.ok(image);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<?> createImage(@RequestBody Image image) {
        
        ProductDetail partialProductDetail = image.getProductDetail();

        
        if (partialProductDetail == null || partialProductDetail.getId() == null) {
            return ResponseEntity.badRequest().body("ProductDetail ID không được để trống");
        }

        
        ProductDetail fullProductDetail = productDetailService.getById(partialProductDetail.getId());

        if (fullProductDetail == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                 .body("Không tìm thấy ProductDetail với ID: " + partialProductDetail.getId());
        }

        
        image.setProductDetail(fullProductDetail);
        
        
        image.setCreateDate(new Date());
        Image savedImage = service.save(image);
        
        return ResponseEntity.ok(savedImage);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Image> updateImage(@PathVariable Integer id, @RequestBody Image imageDetails) {
        Image existingImage = service.getById(id);
        if (existingImage != null) {
            existingImage.setName(imageDetails.getName());
            
            
            if (imageDetails.getProductDetail() != null) {
                existingImage.setProductDetail(imageDetails.getProductDetail());
            }

            existingImage.setUpdateDate(new Date()); 
            
            return ResponseEntity.ok(service.save(existingImage));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteImage(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    
    @GetMapping("/first-image/by-product-detail/{detailId}")
    public ResponseEntity<Image> getFirstImage(@PathVariable Integer detailId) {
        return service.getFirstImageForProductDetail(detailId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-product-detail/{detailId}")
    public ResponseEntity<List<Image>> getImagesByDetailId(@PathVariable Integer detailId) {
        List<Image> images = service.getImagesByProductDetailId(detailId);
        return ResponseEntity.ok(images);
    }
}

