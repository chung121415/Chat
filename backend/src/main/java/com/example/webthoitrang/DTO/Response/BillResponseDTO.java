package com.example.webthoitrang.DTO.Response;

import com.example.webthoitrang.Entity.Bill;
import com.example.webthoitrang.Entity.BillVoucher;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
@Builder
public class BillResponseDTO {
    private Integer id;
    private String code;
    private LocalDateTime createDate;
    private SimpleCustomerDTO customer;
    private SimpleStaffDTO staff;
    private SimplePaymentMethodDTO paymentMethod;
    private BigDecimal grandTotal;
    private BigDecimal subTotal;
    private BigDecimal discountValue;
    private Integer status;
    private Integer orderType;
    private String consigneeName;
    private String phoneNumber;
    private String email;
    private BigDecimal shippingFee;
    private String shippingAddress;
    private List<BillDetailResponseDTO> billDetails;
    private List<BillHistoryResponseDTO> billHistory;
    
    
    private String voucherCode;
    private String voucherDiscountType;
    private BigDecimal voucherDiscountValue;

    public static BillResponseDTO fromEntity(Bill bill) {
        if (bill == null) return null;

        SimpleCustomerDTO customerDTO = null;
        if (bill.getCustomer() != null) {
            customerDTO = SimpleCustomerDTO.builder()
                    .id(bill.getCustomer().getId())
                    .name(bill.getCustomer().getName())
                    .phone(bill.getCustomer().getPhone())
                    .build();
        }

        SimpleStaffDTO staffDTO = null;
        if (bill.getStaff() != null) {
            staffDTO = SimpleStaffDTO.builder()
                    .id(bill.getStaff().getId())
                    .name(bill.getStaff().getName())
                    .build();
        }

        SimplePaymentMethodDTO pmDTO = null;
        if (bill.getPaymentMethod() != null) {
            pmDTO = SimplePaymentMethodDTO.builder()
                    .id(bill.getPaymentMethod().getId())
                    .name(bill.getPaymentMethod().getName())
                    .build();
        }

        List<BillDetailResponseDTO> detailDTOs = null;
        if (bill.getBillDetails() != null) {
            detailDTOs = bill.getBillDetails().stream()
                    .map(BillDetailResponseDTO::fromEntity)
                    .collect(Collectors.toList());
        }

        String vCode = null;
        String vType = null;
        BigDecimal vVal = null;
        if (bill.getBillVouchers() != null && !bill.getBillVouchers().isEmpty()) {
            BillVoucher bv = bill.getBillVouchers().get(0);
            if (bv.getVoucher() != null) {
                vCode = bv.getVoucher().getCode();
                vType = bv.getVoucher().getDiscountType();
                vVal = bv.getVoucher().getDiscountValue();
            }
        }

        return BillResponseDTO.builder()
                .id(bill.getId())
                .code(bill.getCode())
                .createDate(bill.getCreateDate())
                .customer(customerDTO)
                .staff(staffDTO)
                .paymentMethod(pmDTO)
                .grandTotal(bill.getGrandTotal())
                .subTotal(bill.getSubTotal())
                .discountValue(bill.getDiscountValue())
                .status(bill.getStatus())
                .orderType(bill.getOrderType())
                .consigneeName(bill.getConsigneeName())
                .phoneNumber(bill.getPhoneNumber())
                .shippingAddress(bill.getShippingAddress())
                .billDetails(detailDTOs)
                .voucherCode(vCode)
                .voucherDiscountType(vType)
                .voucherDiscountValue(vVal)
                .build();
    }
}