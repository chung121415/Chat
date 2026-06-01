package com.example.webthoitrang.DTO.Response;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
public class PublicProductDTO {

    private Integer id;
    private String name;
    private long price;
    private long originalPrice;
    private String imageUrl;
    private String slug;
    private boolean isOutOfStock;

    private List<ColorDTO> colors;

    private SimpleVariantDTO defaultVariant;

    @Data
    @NoArgsConstructor
    public static class ColorDTO {
        private Integer id;
        private String name;
        private String code;
        private String imageUrl;
        private boolean isOutOfStock;
    }

    @Data
    @NoArgsConstructor
    public static class SimpleVariantDTO {
        private Integer id;
        private long price;
        private long originalPrice;
        private String colorName;
        private String sizeName;
        private String imageUrl;
        private Integer colorId;
        private Integer sizeId;
    }
}