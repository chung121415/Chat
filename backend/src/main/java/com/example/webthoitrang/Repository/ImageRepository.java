package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.Image;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;
@Repository
public interface ImageRepository extends JpaRepository<Image, Integer> {
    Optional<Image> findFirstByProductDetailIdOrderByIdAsc(Integer productDetailId);
    List<Image> findByProductDetailId(Integer productDetailId);
}