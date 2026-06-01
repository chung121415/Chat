package com.example.webthoitrang.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;
import java.util.Set;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "Product")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @Column(name = "Code", insertable = false, updatable = false)
    private String code;

    @Column(name = "Name", nullable = false, length = 255)
    private String name;

    @Column(name = "ImageUrl")
    private String imageUrl;

    @Column(name = "Description", nullable = false, length = 500)
    private String description;

    @ManyToOne
    @JoinColumn(name = "BrandId")
    private Brand brand;

    @ManyToOne
    @JoinColumn(name = "CategoryId")
    private Category category;

    @ManyToOne
    @JoinColumn(name = "MaterialId")
    private Material material;

    @Column(name = "Status", columnDefinition = "INT DEFAULT 1")
    private Integer status = 1;

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    @JsonIgnoreProperties("product")
    private List<ProductDetail> productDetails;

    
    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    @JsonIgnoreProperties("product")
    private List<ProductReview> productReviews;

    
    @Transient
    private Integer quantity;

    @Transient
    private Map<String, BigDecimal> prices;
    @Transient
    private Set<String> sizes;

    @Transient
    private Set<String> colors;

    @Transient
    private Date createdAt;

}