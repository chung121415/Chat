package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.Brand;
import com.example.webthoitrang.Repository.BrandRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class BrandService {
    @Autowired
    private BrandRepository repo;

    public List<Brand> getAll() {
        return repo.findAll();
    }

    public Brand getById(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public Brand save(Brand brand) {
        return repo.save(brand);
    }

    public void delete(Integer id) {
        repo.deleteById(id);
    }
}
