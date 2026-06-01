package com.example.webthoitrang.DTO.Request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RateRequest {
    private ShipmentRequest shipment;

    @Data
    @Builder
    public static class ShipmentRequest {
        @JsonProperty("address_from")
        private Address addressFrom;

        @JsonProperty("address_to")
        private Address addressTo;

        private Parcel parcel;
    }

    @Data
    @Builder
    public static class Address {
        private String city;
        private String district;
    }

    @Data
    @Builder
    public static class Parcel {
        private int cod;
        private int weight; 
        private int width;
        private int height;
        private int length;
    }
}