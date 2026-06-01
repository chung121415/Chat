package com.example.webthoitrang.DTO.Response;

import com.example.webthoitrang.Entity.BillDetail;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
public class BillDetailResponseDTO {
    private Integer id;
    private SimpleProductDetailDTO productDetail;
    private Integer quantity;
    private BigDecimal priceAtPurchase;
    private Integer status;

    public static BillDetailResponseDTO fromEntity(BillDetail bd) {
        if (bd == null) return null;
        return BillDetailResponseDTO.builder()
                .id(bd.getId())
                .productDetail(SimpleProductDetailDTO.fromEntity(bd.getProductDetail()))
                .quantity(bd.getQuantity())
                .priceAtPurchase(bd.getPriceAtPurchase())
                .status(bd.getStatus())
                .build();
    }
}
