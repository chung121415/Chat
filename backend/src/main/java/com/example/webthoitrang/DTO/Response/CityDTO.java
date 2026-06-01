package com.example.webthoitrang.DTO.Response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class CityDTO {
    private String id;
    private String name;
    @JsonProperty("support_carriers")
    private List<String> supportCarriers;
}