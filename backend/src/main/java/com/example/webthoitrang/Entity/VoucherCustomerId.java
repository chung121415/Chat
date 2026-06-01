package com.example.webthoitrang.Entity;

import jakarta.persistence.Column; 
import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Getter @Setter 
public class VoucherCustomerId implements Serializable {

    
    
    @Column(name = "VoucherId")
    private Integer voucherId;

    @Column(name = "CustomerId")
    private Integer customerId;
}