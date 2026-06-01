package com.example.webthoitrang.DTO.Response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class SimplePaymentMethodDTO {
    private Integer id;
    private String name;
}
