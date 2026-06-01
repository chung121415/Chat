package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.Category;
import com.example.webthoitrang.Service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category-list")
public class CategoryController {

    @Autowired
    private CategoryService service;

    @GetMapping()
    public List<Category> getAllCategorys() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable Integer id) {
        Category  category = service.getById(id);
        if ( category != null) {
            return ResponseEntity.ok( category);
        }
        return ResponseEntity.notFound().build();
    }


    @PostMapping
    public  Category createCategory(@RequestBody Category category) {
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        return service.save(category);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(@PathVariable Integer id, @RequestBody Category categoryDetails) {
        Category existingCategory = service.getById(id);
        if (existingCategory != null) {
            existingCategory.setName(categoryDetails.getName());
            if (categoryDetails.getStatus() == null) {
                existingCategory.setStatus(1);
            } else {
                existingCategory.setStatus(categoryDetails.getStatus());
            }
            return ResponseEntity.ok(service.save(existingCategory));
        }
        return ResponseEntity.notFound().build();
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build(); 
    }
}
