package com.example.webthoitrang.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductPageDTO {

    

    private List<PublicProductDTO> content; 
    private int totalPages;                 
    private long totalElements;             
}