package com.example.webthoitrang.DTO.Response;

import lombok.Data;

import java.util.List;

@Data

public class CityResponse {
        private int code;
        private String status;
        private List<CityDTO> data;
}
