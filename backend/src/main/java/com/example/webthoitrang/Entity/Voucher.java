package com.example.webthoitrang.Entity;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "Voucher")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Voucher {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @Column(name = "Code", unique = true)
    private String code;

    @Column(name = "Name")
    private String name;

    @Column(name = "Description")
    private String description;

    @Column(name = "DiscountType")
    private String discountType;

    @Column(name = "DiscountValue")
    private BigDecimal discountValue;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "StartDate")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "EndDate")
    private LocalDate endDate;


    @Column(name = "MinOrderAmount")
    private BigDecimal minOrderAmount;

    @Column(name = "MaxDiscountAmount")
    private BigDecimal maxDiscountAmount;

    @Column(name = "Quantity")
    private Integer quantity;

    @Column(name = "UsageCount", columnDefinition = "INT DEFAULT 0")
    @Builder.Default
    private Integer usageCount = 0;

    @Column(name = "LimitPerCustomer", columnDefinition = "INT DEFAULT 1")
    @Builder.Default
    private Integer limitPerCustomer = 1;

    @Column(name = "Status")
    private Integer status;

    
    
    @OneToMany(mappedBy = "voucher", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties("voucher") 
    private Set<VoucherCustomer> voucherCustomers = new HashSet<>();
}