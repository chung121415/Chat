package com.example.webthoitrang.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "BillVoucher")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillVoucher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BillId")
    private Bill bill;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "VoucherId")
    private Voucher voucher;

    @Column(name = "DiscountValue")
    private BigDecimal discountValue;

    
    @CreationTimestamp
    @Column(name = "UsedDate", updatable = false)
    private LocalDateTime usedDate;
}