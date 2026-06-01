package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.BillDetail;
import com.example.webthoitrang.Service.BillDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bill-details")
@RequiredArgsConstructor
public class BillDetailController {

    private final BillDetailService billDetailService;

    
    @GetMapping
    public ResponseEntity<List<BillDetail>> getAllBillDetails() {
        List<BillDetail> billDetails = billDetailService.getAllBillDetails();
        return ResponseEntity.ok(billDetails);
    }

    
    @GetMapping("/{id}")
    public ResponseEntity<BillDetail> getBillDetailById(@PathVariable Integer id) {
        BillDetail billDetail = billDetailService.getBillDetailById(id);
        return ResponseEntity.ok(billDetail);
    }

    
    @GetMapping("/bill/{billId}")
    public ResponseEntity<List<BillDetail>> getBillDetailsByBillId(@PathVariable Integer billId) {
        List<BillDetail> billDetails = billDetailService.getBillDetailsByBillId(billId);
        return ResponseEntity.ok(billDetails);
    }

    
    @GetMapping("/product-detail/{productDetailId}")
    public ResponseEntity<List<BillDetail>> getBillDetailsByProductDetailId(@PathVariable Integer productDetailId) {
        List<BillDetail> billDetails = billDetailService.getBillDetailsByProductDetailId(productDetailId);
        return ResponseEntity.ok(billDetails);
    }

    
    @PostMapping
    public ResponseEntity<BillDetail> createBillDetail(@RequestBody BillDetail billDetail) {
        BillDetail createdBillDetail = billDetailService.createBillDetail(billDetail);
        return ResponseEntity.ok(createdBillDetail);
    }

    
    @PostMapping("/batch")
    public ResponseEntity<List<BillDetail>> createMultipleBillDetails(@RequestBody List<BillDetail> billDetails) {
        List<BillDetail> createdBillDetails = billDetailService.createMultipleBillDetails(billDetails);
        return ResponseEntity.ok(createdBillDetails);
    }

    
    @PutMapping("/{id}")
    public ResponseEntity<BillDetail> updateBillDetail(@PathVariable Integer id, @RequestBody BillDetail billDetail) {
        billDetail.setId(id);
        BillDetail updatedBillDetail = billDetailService.updateBillDetail(billDetail);
        return ResponseEntity.ok(updatedBillDetail);
    }

    
    @PatchMapping("/{id}/status")
    public ResponseEntity<BillDetail> updateBillDetailStatus(
            @PathVariable Integer id,
            @RequestBody Integer status) {

        BillDetail updatedBillDetail = billDetailService.updateBillDetailStatus(id, status);
        return ResponseEntity.ok(updatedBillDetail);
    }

    
    @PatchMapping("/{id}/quantity")
    public ResponseEntity<BillDetail> updateBillDetailQuantity(
            @PathVariable Integer id,
            @RequestBody Integer quantity) {

        BillDetail updatedBillDetail = billDetailService.updateBillDetailQuantity(id, quantity);
        return ResponseEntity.ok(updatedBillDetail);
    }

    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBillDetail(@PathVariable Integer id) {
        billDetailService.deleteBillDetail(id);
        return ResponseEntity.ok().build();
    }

    
    @DeleteMapping("/batch")
    public ResponseEntity<Void> deleteMultipleBillDetails(@RequestBody List<Integer> ids) {
        billDetailService.deleteMultipleBillDetails(ids);
        return ResponseEntity.ok().build();
    }

    
    @GetMapping("/bill/{billId}/summary")
    public ResponseEntity<Map<String, Object>> getBillDetailsSummary(@PathVariable Integer billId) {
        Map<String, Object> summary = billDetailService.getBillDetailsSummary(billId);
        return ResponseEntity.ok(summary);
    }

    
    @GetMapping("/product-detail/{productDetailId}/exists")
    public ResponseEntity<Boolean> isProductDetailInBills(@PathVariable Integer productDetailId) {
        boolean exists = billDetailService.isProductDetailInBills(productDetailId);
        return ResponseEntity.ok(exists);
    }

    
    @GetMapping("/top-selling")
    public ResponseEntity<List<Map<String, Object>>> getTopSellingProducts(
            @RequestParam(defaultValue = "10") int limit) {

        List<Map<String, Object>> topProducts = billDetailService.getTopSellingProducts(limit);
        return ResponseEntity.ok(topProducts);
    }
}