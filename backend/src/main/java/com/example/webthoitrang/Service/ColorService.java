package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.Color;
import com.example.webthoitrang.Repository.ColorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class ColorService {
    @Autowired
    private ColorRepository repo;

    public List<Color> getAll() {
        return repo.findAll();
    }

    public Color getById(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public Color save(Color color) {
        return repo.save(color);
    }

    public void delete(Integer id) {
        repo.deleteById(id);
    }
}
