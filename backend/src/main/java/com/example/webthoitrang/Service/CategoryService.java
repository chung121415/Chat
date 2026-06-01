package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.Category;
import com.example.webthoitrang.Repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class CategoryService {
    @Autowired
    private CategoryRepository repo;

    public List<Category> getAll() {
        return repo.findAll();
    }

    public Category getById(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public Category save(Category category) {
        return repo.save(category);
    }

    public void delete(Integer id) {
        repo.deleteById(id);
    }
}
