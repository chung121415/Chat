package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.Provinces;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProvinceRepository extends JpaRepository<Provinces, Integer> {
}