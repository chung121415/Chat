package com.example.webthoitrang.Controller;

import com.example.webthoitrang.DTO.Request.RateRequest;
import com.example.webthoitrang.Service.GoshipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shipping")
public class ShippingController {

    @Autowired
    private GoshipService goshipService;

    
    @PostMapping("/calculate-fee")
    public ResponseEntity<?> calculateFee(@RequestBody RateRequest request) {
        try {
            Object result = goshipService.getRates(request);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Lỗi khi tính phí vận chuyển: " + e.getMessage());
        }
    }

    
    @GetMapping("/track/{trackingNumber}")
    public ResponseEntity<?> trackOrder(@PathVariable String trackingNumber) {
        
        if (trackingNumber == null || trackingNumber.equalsIgnoreCase("null") || trackingNumber.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Đơn hàng chưa có mã vận đơn thực tế.");
        }
        Object result = goshipService.getTracking(trackingNumber);
        return ResponseEntity.ok(result);
    }

    
    @GetMapping("/provinces")
    public ResponseEntity<?> getProvinces() {
        Object result = goshipService.getProvinces();
        return result != null ? ResponseEntity.ok(result) : ResponseEntity.internalServerError().build();
    }

    
    @GetMapping("/districts/{cityId}")
    public ResponseEntity<?> getDistricts(@PathVariable String cityId) {
        Object result = goshipService.getDistricts(cityId);
        return result != null ? ResponseEntity.ok(result) : ResponseEntity.internalServerError().build();
    }

    
    @GetMapping("/wards/{districtId}")
    public ResponseEntity<?> getWards(@PathVariable String districtId) {
        Object result = goshipService.getWards(districtId);
        return result != null ? ResponseEntity.ok(result) : ResponseEntity.internalServerError().build();
    }
}