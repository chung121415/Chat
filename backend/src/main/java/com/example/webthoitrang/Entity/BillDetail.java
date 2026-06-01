package com.example.webthoitrang.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "BillDetail")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @Column(name = "BillId", insertable = false, updatable = false)
    private Integer billId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BillId") 
    @JsonIgnore
    private Bill bill;

    @Column(name = "ProductDetailId", insertable = false, updatable = false)
    private Integer productDetailId;

    @ManyToOne(fetch = FetchType.EAGER) 
    @JoinColumn(name = "ProductDetailId")
    private ProductDetail productDetail;

    
    @Column(name = "Quantity", nullable = false)
    private Integer quantity;

    @Column(name = "PriceAtPurchase", nullable = false, precision = 18, scale = 2)
    private BigDecimal priceAtPurchase;

    @Column(name = "Status")
    private Integer status = 1;
}