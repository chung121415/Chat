package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.Provinces;
import com.example.webthoitrang.Entity.Districts;
import com.example.webthoitrang.Entity.Wards;
import com.example.webthoitrang.Repository.ProvinceRepository;
import com.example.webthoitrang.Repository.DistrictRepository;
import com.example.webthoitrang.Repository.WardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LocationService {

    @Autowired
    private ProvinceRepository provinceRepository;

    @Autowired
    private DistrictRepository districtRepository;

    @Autowired
    private WardRepository wardRepository;

    public List<Provinces> getAllProvinces() {
        return provinceRepository.findAll();
    }

    public List<Districts> getDistrictsByProvinceId(Integer provinceId) {
        return districtRepository.findByProvinceId(provinceId);
    }

    public List<Wards> getWardsByDistrictId(Integer districtId) {
        return wardRepository.findByDistrictId(districtId);
    }
}