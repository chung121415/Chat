package com.example.webthoitrang.DTO.Response;
import com.example.webthoitrang.Entity.Bill;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class BillSummaryDTO {

    private Integer id;
    private String code;
    private LocalDateTime createDate;
    private String customerName;
    private String customerPhone;
    private String staffName;
    private BigDecimal grandTotal;
    private Integer status;

    
    private Integer orderType;

    public static BillSummaryDTO fromEntity(Bill bill) {
        if (bill == null) return null;

        
        String staffName = (bill.getStaff() != null) ? bill.getStaff().getName() : "N/A";

        
        String customerDisplayName = bill.getConsigneeName() != null ? bill.getConsigneeName() : "N/A";

        
        if ("N/A".equals(customerDisplayName) && bill.getCustomer() != null) {
            customerDisplayName = bill.getCustomer().getName();
        }

        return BillSummaryDTO.builder()
                .id(bill.getId())
                .code(bill.getCode())
                .createDate(bill.getCreateDate())
                .customerName(customerDisplayName) 
                .customerPhone(bill.getPhoneNumber() != null ? bill.getPhoneNumber() : "N/A")
                .staffName(staffName)
                .grandTotal(bill.getGrandTotal())
                .status(bill.getStatus())

                
                .orderType(bill.getOrderType())

                .build();
    }
}