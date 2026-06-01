package com.example.webthoitrang.DTO.Response;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
public class ProductDetailViewDTO {

    private Integer id;
    private String name;
    private String description;
    private String sku;
    private String brandName;
    private String materialName;
    private List<VariantDTO> variants;
    private List<ColorDTO> availableColors;
    private List<SizeDTO> availableSizes;

    @Data
    @NoArgsConstructor
    public static class VariantDTO {
        private Integer id;
        private long price;
        private long originalPrice;
        private int quantity;
        private Integer colorId;
        private Integer sizeId;
        private List<String> images;
        private boolean isOutOfStock;
        private String sku;
    }

    @Data
    @NoArgsConstructor
    public static class ColorDTO {
        private Integer id;
        private String name;
        private String code;
    }

    @Data
    @NoArgsConstructor
    public static class SizeDTO {
        private Integer id;
        private String name;
    }
}