package com.example.webthoitrang.DTO.Request;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class PlaceOrderRequestDTO {
    private CustomerInfoDTO customer;
    private List<CartItemDTO> items;
    private String paymentMethod;
    private String shippingMethod;
    private BigDecimal subtotal;
    private BigDecimal shippingFee;
    private BigDecimal discount;
    private String voucherCode;
    private BigDecimal total;
}