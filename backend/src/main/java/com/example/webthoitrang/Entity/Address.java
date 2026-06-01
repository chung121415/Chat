package com.example.webthoitrang.Entity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Address")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CustomerId", nullable = false)
    @JsonIgnore
    private Customer customer;

    

    
    @Column(name = "ProvinceId")
    private Integer provinceId;

    @ManyToOne(fetch = FetchType.EAGER) 
    @JoinColumn(name = "ProvinceId", insertable = false, updatable = false)
    private Provinces province;

    
    @Column(name = "DistrictId")
    private Integer districtId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "DistrictId", insertable = false, updatable = false)
    private Districts district;

    
    @Column(name = "WardId")
    private Integer wardId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "WardId", insertable = false, updatable = false)
    private Wards ward;

    

    @Column(name = "DetailAddress", length = 255)
    private String detailAddress; 

    @Column(name = "IsDefault", columnDefinition = "BIT DEFAULT 0")
    private Boolean isDefault = false;

}