package com.example.webthoitrang.DTO.Response;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VoucherValidationDTO {
    private BigDecimal discountAmount; 
    private String message;
    private String error;
    private String voucherCode;

    
    private BigDecimal discountValue; 
    private String discountType;      

    
    public VoucherValidationDTO(String error) {
        this.error = error;
    }

    public VoucherValidationDTO(BigDecimal discountAmount, String message) {
        this.discountAmount = discountAmount;
        this.message = message;
    }
}