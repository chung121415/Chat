package com.example.webthoitrang.DTO.Request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BillDetailRequestDTO {
    private IdWrapper productDetail;
    private int quantity;
    private double priceAtPurchase; 

    @Getter
    @Setter
    public static class IdWrapper {
        private Integer id;
    }
}
