package com.example.webthoitrang.Entity;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Date;

@Entity
@Table(name = "ProductReview")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ProductReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ProductId", nullable = false)
    @JsonIgnoreProperties({"productReviews", "productDetails"}) 
    private Product product;

    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CustomerId", nullable = false)
    @JsonIgnoreProperties({"productReviews"})
    private Customer customer;

    @Column(name = "Rating", nullable = false)
    private Integer rating; 

    @Column(name = "Title", length = 255)
    private String title;

    @Column(name = "Content", length = 1000)
    private String content;

    @Column(name = "ReviewDate")
    @Temporal(TemporalType.TIMESTAMP) 
    private Date reviewDate;

    @Column(name = "IsVerified", columnDefinition = "BIT DEFAULT 0")
    private Boolean isVerified = false; 

    @Column(name = "Status", columnDefinition = "INT DEFAULT 1")
    private Integer status = 1;
}