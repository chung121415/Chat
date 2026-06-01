package com.example.webthoitrang.DTO.Request;

import lombok.Data;

@Data
public class CustomerInfoDTO {
    private String name;
    private String phone;
    private String email;
    private String address;
    private String notes;
    private Integer accountId;
}