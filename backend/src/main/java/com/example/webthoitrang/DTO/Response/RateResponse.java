package com.example.webthoitrang.DTO.Response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class RateResponse {
    private int code;
    private String status;
    private List<CarrierRate> data;

    @Data
    public static class CarrierRate {
        private String id; 
        @JsonProperty("carrier_name")
        private String carrierName; 
        @JsonProperty("carrier_logo")
        private String carrierLogo;
        @JsonProperty("service_type")
        private String serviceType;
        private double total; 
        @JsonProperty("expected_delivery_time")
        private String expectedDeliveryTime; 
    }
}