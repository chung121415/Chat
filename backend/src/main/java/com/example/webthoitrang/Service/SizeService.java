package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.Size;
import com.example.webthoitrang.Repository.SizeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class SizeService {
    @Autowired
    private SizeRepository repo;

    public List<Size> getAll() {
        return repo.findAll();
    }

    public Size getById(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public Size save(Size size) {
        return repo.save(size);
    }

    public void delete(Integer id) {
        repo.deleteById(id);
    }
}
