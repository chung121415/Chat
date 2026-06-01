package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.Districts;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DistrictRepository extends JpaRepository<Districts, Integer> {
    List<Districts> findByProvinceId(Integer provinceId);
}