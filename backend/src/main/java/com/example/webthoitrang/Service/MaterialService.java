package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.Material;
import com.example.webthoitrang.Repository.MaterialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class MaterialService {
    @Autowired
    private MaterialRepository repo;

    public List<Material> getAll() {
        return repo.findAll();
    }

    public Material getById(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public Material save(Material material) {
        return repo.save(material);
    }

    public void delete(Integer id) {
        repo.deleteById(id);
    }
}
