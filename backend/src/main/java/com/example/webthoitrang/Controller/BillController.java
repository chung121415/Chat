package com.example.webthoitrang.Controller;

import com.example.webthoitrang.DTO.Response.*;
import com.example.webthoitrang.Entity.Bill;
import com.example.webthoitrang.Entity.ProductDetail;
import com.example.webthoitrang.Service.BillService;
import com.example.webthoitrang.Service.ProductDetailService;
import com.example.webthoitrang.DTO.Request.BillRequestDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Comparator;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api")
public class BillController {

    @Autowired
    private BillService billService;

    @Autowired
    private ProductDetailService productDetailService;

    private static final Pattern NUMERIC_PATTERN = Pattern.compile("-?\\d+(\\.\\d+)?");

    private BillResponseDTO convertToBillResponseDTO(Bill bill) {
        if (bill == null)
            return null;

        List<BillDetailResponseDTO> detailDTOs = new ArrayList<>();
        if (bill.getBillDetails() != null) {
            detailDTOs = bill.getBillDetails().stream().map(detail -> {
                SimpleProductDetailDTO productDTO = null;
                if (detail.getProductDetail() != null) {
                    productDTO = SimpleProductDetailDTO.builder()
                            .id(detail.getProductDetail().getId())
                            .productName(detail.getProductDetail().getProduct() != null
                                    ? detail.getProductDetail().getProduct().getName()
                                    : "N/A")
                            .colorName(detail.getProductDetail().getColor() != null
                                    ? detail.getProductDetail().getColor().getName()
                                    : "N/A")
                            .sizeName(detail.getProductDetail().getSize() != null
                                    ? detail.getProductDetail().getSize().getName()
                                    : "N/A")
                            .materialName(detail.getProductDetail().getProduct() != null
                                    && detail.getProductDetail().getProduct().getMaterial() != null
                                            ? detail.getProductDetail().getProduct().getMaterial().getName()
                                            : "N/A")
                            .code(detail.getProductDetail().getCode())
                            .build();
                }
                return BillDetailResponseDTO.builder()
                        .id(detail.getId())
                        .productDetail(productDTO)
                        .quantity(detail.getQuantity())
                        .priceAtPurchase(
                                detail.getPriceAtPurchase() != null ? detail.getPriceAtPurchase() : BigDecimal.ZERO)
                        .status(detail.getStatus())
                        .build();
            }).collect(Collectors.toList());
        }

        SimpleStaffDTO staffDTO = null;
        if (bill.getStaff() != null) {
            staffDTO = SimpleStaffDTO.builder().id(bill.getStaff().getId()).name(bill.getStaff().getName()).build();
        }

        SimplePaymentMethodDTO paymentDTO = null;
        if (bill.getPaymentMethod() != null) {
            paymentDTO = SimplePaymentMethodDTO.builder().id(bill.getPaymentMethod().getId())
                    .name(bill.getPaymentMethod().getName()).build();
        }

        List<BillHistoryResponseDTO> historyDTOs = new ArrayList<>();
        if (bill.getBillHistories() != null) {
            historyDTOs = bill.getBillHistories().stream()
                    .map(BillHistoryResponseDTO::fromEntity)
                    .sorted(Comparator.comparing(BillHistoryResponseDTO::getUpdateDate).reversed())
                    .collect(Collectors.toList());
        }

        String vCode = null;
        String vType = null;
        BigDecimal vVal = null;
        if (bill.getBillVouchers() != null && !bill.getBillVouchers().isEmpty()) {
            com.example.webthoitrang.Entity.BillVoucher bv = bill.getBillVouchers().get(0);
            if (bv.getVoucher() != null) {
                vCode = bv.getVoucher().getCode();
                vType = bv.getVoucher().getDiscountType();
                vVal = bv.getVoucher().getDiscountValue();
            }
        }

        return BillResponseDTO.builder()
                .id(bill.getId())
                .code(bill.getCode())
                .staff(staffDTO)
                .paymentMethod(paymentDTO)
                .billDetails(detailDTOs)
                .billHistory(historyDTOs)
                .createDate(bill.getCreateDate())
                .grandTotal(bill.getGrandTotal() != null ? bill.getGrandTotal() : BigDecimal.ZERO)
                .subTotal(bill.getSubTotal() != null ? bill.getSubTotal() : BigDecimal.ZERO)
                .discountValue(bill.getDiscountValue() != null ? bill.getDiscountValue() : BigDecimal.ZERO)
                .shippingFee(bill.getShippingFee() != null ? bill.getShippingFee() : BigDecimal.ZERO)
                .consigneeName(bill.getConsigneeName())
                .email(bill.getEmail())
                .phoneNumber(bill.getPhoneNumber())
                .shippingAddress(bill.getShippingAddress())
                .status(bill.getStatus())
                .voucherCode(vCode)
                .voucherDiscountType(vType)
                .voucherDiscountValue(vVal)
                .build();
    }

    @PostMapping("/bills")
    public ResponseEntity<BillResponseDTO> createBill(@RequestBody BillRequestDTO billRequestDTO) {
        Bill createdBill = billService.createBill(billRequestDTO);
        Bill fullBill = billService.getBillWithDetails(createdBill.getId());
        return ResponseEntity.ok(convertToBillResponseDTO(fullBill));
    }

    @GetMapping("/bills")
    public ResponseEntity<Page<BillResponseDTO>> getAllBills(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection,
            @RequestParam(defaultValue = "all") String status,
            @RequestParam(required = false) Integer orderType,
            @RequestParam(required = false) String search) {

        Sort sort = sortDirection.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Integer statusFilter = "all".equalsIgnoreCase(status) ? null : Integer.parseInt(status);

        Page<BillResponseDTO> billPage = billService.getAllBills(statusFilter, orderType, search, pageable);
        return ResponseEntity.ok(billPage);
    }

    @GetMapping("/bills/{id}")
    public ResponseEntity<BillResponseDTO> getBillById(@PathVariable String id) {
        Bill bill = null;
        String formattedId = id.trim().toUpperCase();

        if (formattedId.startsWith("BILL")) {
            bill = billService.getBillByCode(formattedId);
        } else if (NUMERIC_PATTERN.matcher(formattedId).matches()) {
            try {
                bill = billService.getBillWithDetails(Integer.parseInt(formattedId));
            } catch (NumberFormatException e) {
                return ResponseEntity.badRequest().build();
            }
        }

        if (bill == null)
            return ResponseEntity.notFound().build();

        Bill fullBill = billService.getBillWithDetails(bill.getId());
        return ResponseEntity.ok(convertToBillResponseDTO(fullBill));
    }

    @GetMapping("/bills/code/{code}")
    public ResponseEntity<BillResponseDTO> getBillByCode(@PathVariable String code) {
        String formattedCode = code.trim().toUpperCase();
        Bill bill = billService.getBillWithDetailsByCode(formattedCode);
        if (bill == null)
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok(convertToBillResponseDTO(bill));
    }

    @PutMapping("/bills/{id}")
    public ResponseEntity<BillResponseDTO> updateBill(@PathVariable Integer id, @RequestBody Bill bill) {
        bill.setId(id);
        Bill updatedBill = billService.updateBill(bill);
        Bill fullBill = billService.getBillWithDetails(updatedBill.getId());
        return ResponseEntity.ok(convertToBillResponseDTO(fullBill));
    }

    @PatchMapping("/bills/{id}/status")
    public ResponseEntity<BillResponseDTO> updateBillStatus(
            @PathVariable Integer id,
            @RequestBody Map<String, Object> requestBody) {

        Integer newStatus = null;
        if (requestBody.get("status") != null) {
            newStatus = Integer.parseInt(requestBody.get("status").toString());
        }
        String note = (String) requestBody.get("note");

        Bill updatedBill = billService.updateBillStatus(id, newStatus, note);
        Bill fullBill = billService.getBillWithDetails(updatedBill.getId());
        return ResponseEntity.ok(convertToBillResponseDTO(fullBill));
    }

    @DeleteMapping("/bills/{id}")
    public ResponseEntity<Void> deleteBill(@PathVariable Integer id) {
        billService.deleteBill(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/bills/status/{status}")
    public ResponseEntity<List<BillResponseDTO>> getBillsByStatus(@PathVariable Integer status) {
        List<Bill> bills = billService.getBillsByStatus(status);
        return ResponseEntity.ok(bills.stream().map(this::convertToBillResponseDTO).collect(Collectors.toList()));
    }

    @GetMapping("/bills/date-range")
    public ResponseEntity<List<BillResponseDTO>> getBillsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<Bill> bills = billService.getBillsByDateRange(startDate, endDate);
        return ResponseEntity.ok(bills.stream().map(this::convertToBillResponseDTO).collect(Collectors.toList()));
    }

    @GetMapping("/bills/staff/{staffId}")
    public ResponseEntity<List<BillResponseDTO>> getBillsByStaff(@PathVariable Integer staffId) {
        List<Bill> bills = billService.getBillsByStaffId(staffId);
        return ResponseEntity.ok(bills.stream().map(this::convertToBillResponseDTO).collect(Collectors.toList()));
    }

    @GetMapping("/bills/{id}/with-details")
    public ResponseEntity<BillResponseDTO> getBillWithDetails(@PathVariable Integer id) {
        Bill bill = billService.getBillWithDetails(id);
        if (bill == null)
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok(convertToBillResponseDTO(bill));
    }

    @GetMapping("/dashboard/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        if (startDate == null || endDate == null) {
            endDate = LocalDateTime.now();
            startDate = endDate.minusDays(7).withHour(0).withMinute(0).withSecond(0).withNano(0);
        }

        Map<String, Object> stats = billService.getDashboardStatistics(startDate, endDate);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/dashboard/low-stock-detail")
    public ResponseEntity<List<SimpleProductDetailDTO>> getLowStockDetail(
            @RequestParam(defaultValue = "10") int threshold) {
        List<ProductDetail> details = productDetailService.getLowStockDetail(threshold);
        List<SimpleProductDetailDTO> dtos = details.stream().map(detail -> SimpleProductDetailDTO.builder()
                .id(detail.getId())
                .name(detail.getProduct().getName() + " - " + detail.getColor().getName() + " / "
                        + detail.getSize().getName())
                .quantity(detail.getQuantity())
                .build()).collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/dashboard/new-orders-detail")
    public ResponseEntity<List<BillResponseDTO>> getNewOrdersDetail(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<Bill> bills = billService.getNewOrdersDetail(startDate, endDate);
        List<BillResponseDTO> dtos = bills.stream()
                .map(this::convertToBillResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }


    @GetMapping("/bills/phone/{phoneNumber}")
    public ResponseEntity<Page<BillResponseDTO>> getBillsByPhoneNumber(
            @PathVariable String phoneNumber,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<BillResponseDTO> billPage = billService.getBillsByPhoneNumber(phoneNumber, pageable);

        return ResponseEntity.ok(billPage);
    }

    @PatchMapping("/bills/{id}/cancel")
    public ResponseEntity<?> cancelBill(
            @PathVariable Integer id,
            @RequestBody Map<String, String> request) {
        try {
            String note = request.get("note");
            Bill cancelledBill = billService.cancelBill(id, note);
            return ResponseEntity.ok(convertToBillResponseDTO(cancelledBill));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}