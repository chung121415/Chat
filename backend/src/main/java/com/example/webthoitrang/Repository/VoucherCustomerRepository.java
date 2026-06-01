package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.VoucherCustomer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VoucherCustomerRepository extends JpaRepository<VoucherCustomer, Integer> {

    
    void deleteByVoucherId(Integer voucherId);

    
    boolean existsByVoucherId(Integer voucherId);

    
    boolean existsByVoucherIdAndCustomerId(Integer voucherId, Integer customerId);

    
    List<VoucherCustomer> findByVoucherId(Integer voucherId);
}