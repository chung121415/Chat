package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.Provinces;
import com.example.webthoitrang.Entity.Districts;
import com.example.webthoitrang.Entity.Wards;
import com.example.webthoitrang.Service.LocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Collections;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    @Autowired
    private LocationService locationService;

    @GetMapping("/provinces")
    public ResponseEntity<List<Provinces>> getAllProvinces() {
        return ResponseEntity.ok(locationService.getAllProvinces());
    }

    
    @GetMapping("/districts")
    public ResponseEntity<List<Districts>> getDistrictsByProvinceId(@RequestParam(required = false) Integer provinceId) {
        if (provinceId == null) {
            return ResponseEntity.ok(Collections.emptyList());
        }
        return ResponseEntity.ok(locationService.getDistrictsByProvinceId(provinceId));
    }

    
    @GetMapping("/wards")
    public ResponseEntity<List<Wards>> getWardsByDistrictId(@RequestParam(required = false) Integer districtId) {
        if (districtId == null) {
            return ResponseEntity.ok(Collections.emptyList());
        }
        return ResponseEntity.ok(locationService.getWardsByDistrictId(districtId));
    }
}