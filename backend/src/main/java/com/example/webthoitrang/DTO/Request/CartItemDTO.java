package com.example.webthoitrang.DTO.Request;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CartItemDTO {
    private Integer variantId; 
    private Integer quantity;
    private BigDecimal price;
    
}