package com.example.webthoitrang.DTO.Request;
import lombok.Getter;
import lombok.Setter;
import java.util.List;
@Getter
@Setter
public class BillRequestDTO {
        private IdWrapper staff;
        private IdWrapper customer;
        private IdWrapper paymentMethod;
        private List<BillDetailRequestDTO> billDetails;
        private double grandTotal;
        private double subTotal;
        private double discountValue;
        private double shippingFee;
        private String consigneeName;
        private String email;
        private String phoneNumber;
        private String shippingAddress;
        private Integer voucherId;
        private Integer orderType;
        @Getter
        @Setter
        public static class IdWrapper {
            private Integer id;
        }
}
