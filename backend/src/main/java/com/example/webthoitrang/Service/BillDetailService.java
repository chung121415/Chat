package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.BillDetail;
import com.example.webthoitrang.Repository.BillDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class BillDetailService {

    @Autowired
    private BillDetailRepository repo;

    
    public List<BillDetail> getAllBillDetails() {
        return repo.findAll();
    }

    
    public BillDetail getBillDetailById(Integer id) {
        return repo.findById(id).orElse(null);
    }

    
    public List<BillDetail> getBillDetailsByBillId(Integer billId) {
        return repo.findByBillId(billId);
    }

    
    public List<BillDetail> getBillDetailsByProductDetailId(Integer productDetailId) {
        return repo.findByProductDetailId(productDetailId);
    }

    
    public BillDetail createBillDetail(BillDetail billDetail) {
        return repo.save(billDetail);
    }

    
    public List<BillDetail> createMultipleBillDetails(List<BillDetail> billDetails) {
        return repo.saveAll(billDetails);
    }

    
    public BillDetail updateBillDetail(BillDetail billDetail) {
        return repo.save(billDetail);
    }

    
    public BillDetail updateBillDetailStatus(Integer id, Integer status) {
        BillDetail detail = getBillDetailById(id);
        if (detail != null) {
            detail.setStatus(status);
            return repo.save(detail);
        }
        return null;
    }

    
    public BillDetail updateBillDetailQuantity(Integer id, Integer quantity) {
        BillDetail detail = getBillDetailById(id);
        if (detail != null) {
            detail.setQuantity(quantity);
            return repo.save(detail);
        }
        return null;
    }

    
    public void deleteBillDetail(Integer id) {
        repo.deleteById(id);
    }

    
    public void deleteMultipleBillDetails(List<Integer> ids) {
        repo.deleteAllById(ids);
    }

    
    public Map<String, Object> getBillDetailsSummary(Integer billId) {
        
        return null;
    }

    
    public boolean isProductDetailInBills(Integer productDetailId) {
        return repo.existsByProductDetailId(productDetailId);
    }

    
    public List<Map<String, Object>> getTopSellingProducts(int limit) {
        
        return null;
    }
}