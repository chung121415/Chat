package com.example.webthoitrang.DTO.Request;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
public class ProductFilterDTO {

    
    private Integer categoryId;

    
    private long minPrice;
    private long maxPrice;

    
    private List<Integer> colorIds;

    
    private List<Integer> sizeIds;

    
    private String sortBy;

    private List<Integer> brandIds;

    private String keyword;
}