package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.Material;
import com.example.webthoitrang.Service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/material-list")
public class MaterialController {

    @Autowired
    private MaterialService service;

    
    @GetMapping()
    public List<Material> getAllMaterials() {
        return service.getAll();
    }

    
    @GetMapping("/{id}")
    public ResponseEntity<Material> getMaterialById(@PathVariable Integer id) {
        Material  material = service.getById(id);
        if ( material != null) {
            return ResponseEntity.ok( material);
        }
        return ResponseEntity.notFound().build();
    }

    
    @PostMapping
    public  Material createMaterial(@RequestBody Material material) {
        if (material.getStatus() == null) {
            material.setStatus(1);
        }
        return service.save(material);
    }

    
    @PutMapping("/{id}")
    public ResponseEntity<Material> updateMaterial(@PathVariable Integer id, @RequestBody Material materialDetails) {
        Material existingMaterial = service.getById(id);
        if (existingMaterial != null) {
            existingMaterial.setName(materialDetails.getName());
            if (materialDetails.getStatus() == null) {
                existingMaterial.setStatus(1);
            } else {
                existingMaterial.setStatus(materialDetails.getStatus());
            }
            return ResponseEntity.ok(service.save(existingMaterial));
        }
        return ResponseEntity.notFound().build();
    }

    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMaterial(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build(); 
    }
}
