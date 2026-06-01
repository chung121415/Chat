

package com.example.webthoitrang.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "VoucherCustomer")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoucherCustomer {

    
    @EmbeddedId
    private VoucherCustomerId id; 

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("voucherId") 
    @JoinColumn(name = "VoucherId")
    private Voucher voucher;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("customerId") 
    @JoinColumn(name = "CustomerId")
    private Customer customer;

    

    @Column(name = "CreateDate")
    private LocalDateTime createDate;

    @Column(name = "Status")
    private Integer status;

    @PrePersist
    public void prePersist() {
        this.createDate = LocalDateTime.now();
        if (this.status == null) this.status = 1;
    }
}