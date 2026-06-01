package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.Brand;
import com.example.webthoitrang.Service.BrandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/brand-list")
public class BrandController {

    @Autowired
    private BrandService service;

    @GetMapping()
    public List<Brand> getAllBrands() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Brand> getBrandById(@PathVariable Integer id) {
        Brand brand = service.getById(id);
        return brand != null ? ResponseEntity.ok(brand) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public Brand createBrand(@RequestBody Brand brand) {
        if (brand.getStatus() == null) {
            brand.setStatus(1);
        }
        return service.save(brand);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Brand> updateBrand(@PathVariable Integer id, @RequestBody Brand brandDetails) {
        Brand existingBrand = service.getById(id);
        if (existingBrand != null) {
            existingBrand.setName(brandDetails.getName());
            existingBrand.setStatus(brandDetails.getStatus() == null ? 1 : brandDetails.getStatus());
            return ResponseEntity.ok(service.save(existingBrand));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBrand(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}