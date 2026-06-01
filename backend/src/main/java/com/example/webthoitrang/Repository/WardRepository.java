package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.Wards;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WardRepository extends JpaRepository<Wards, Integer> {
    List<Wards> findByDistrictId(Integer districtId);
}