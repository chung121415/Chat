package com.example.webthoitrang.Controller;

import com.example.webthoitrang.DTO.Request.ApplyVoucherRequestDTO;
import com.example.webthoitrang.DTO.Request.ProductFilterDTO;
import com.example.webthoitrang.DTO.Response.PublicProductDTO;
import com.example.webthoitrang.DTO.Response.ProductDetailViewDTO;
import com.example.webthoitrang.DTO.Response.ProductPageDTO;
import com.example.webthoitrang.DTO.Response.VoucherValidationDTO;
import com.example.webthoitrang.Service.PublicProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.webthoitrang.DTO.Request.PlaceOrderRequestDTO;

import java.util.List;
import java.util.Map;
import com.example.webthoitrang.Entity.Bill;
@RestController
@RequestMapping("/api/public")
public class PublicProductController {

    @Autowired
    private PublicProductService publicProductService;

    @GetMapping("/products")
    
    public ResponseEntity<ProductPageDTO> getPublicProducts(
            ProductFilterDTO filters,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "9") int size
    ) {
        Pageable pageable = PageRequest.of(page - 1, size);
        
        ProductPageDTO productPage = publicProductService.getPublicProducts(filters, pageable);
        return ResponseEntity.ok(productPage);
    }

    @PostMapping("/voucher/apply")
    public ResponseEntity<VoucherValidationDTO> applyVoucher(@RequestBody ApplyVoucherRequestDTO request) {
        VoucherValidationDTO response = publicProductService.applyVoucher(request);
        if (response.getError() != null) {
            
            return ResponseEntity.badRequest().body(response);
        }
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/product/{id}")
    public ResponseEntity<ProductDetailViewDTO> getProductById(@PathVariable Integer id) {
        ProductDetailViewDTO product = publicProductService.getProductDetailViewById(id);
        return ResponseEntity.ok(product);
    }

    @PostMapping("/place-order")
    public ResponseEntity<?> placeOrder(@RequestBody PlaceOrderRequestDTO orderRequest) {
        try {
            Bill newBill = publicProductService.placeOnlineOrder(orderRequest);
            return ResponseEntity.ok(newBill);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(java.util.Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/categories")
    public ResponseEntity<List<?>> getCategories() {
        return ResponseEntity.ok(publicProductService.getAvailableCategories());
    }

    @GetMapping("/brands")
    public ResponseEntity<List<?>> getBrands() {
        return ResponseEntity.ok(publicProductService.getAvailableBrands());
    }

    @GetMapping("/colors")
    public ResponseEntity<List<?>> getColors() {
        return ResponseEntity.ok(publicProductService.getAvailableColors());
    }

    @GetMapping("/sizes")
    public ResponseEntity<List<?>> getSizes() {
        return ResponseEntity.ok(publicProductService.getAvailableSizes());
    }

    @GetMapping("/products/price-range")
    public ResponseEntity<Map<String, Long>> getPriceRange() {
        return ResponseEntity.ok(publicProductService.getPriceRange());
    }
}