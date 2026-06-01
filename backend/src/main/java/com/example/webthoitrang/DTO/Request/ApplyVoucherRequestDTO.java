package com.example.webthoitrang.DTO.Request;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ApplyVoucherRequestDTO {
    private String code;
    private BigDecimal cartTotal;
    private Integer customerId;
}