package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.Image;
import com.example.webthoitrang.Repository.ImageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.List;
@Service
public class ImageService {
    @Autowired
    private ImageRepository repo;

    public List<Image> getAll() {
        return repo.findAll();
    }

    public Image getById(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public Image save(Image color) {
        return repo.save(color);
    }

    public void delete(Integer id) {
        repo.deleteById(id);
    }

    public Optional<Image> getFirstImageForProductDetail(Integer productDetailId) {
        return repo.findFirstByProductDetailIdOrderByIdAsc(productDetailId);
    }
    public List<Image> getImagesByProductDetailId(Integer productDetailId) {
        return repo.findByProductDetailId(productDetailId);
    }
}
