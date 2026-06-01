package com.example.webthoitrang.Repository;
import java.util.List;

import com.example.webthoitrang.Entity.BillVoucher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BillVoucherRepository extends JpaRepository<BillVoucher, Integer> {

    @Query("SELECT COUNT(bv) FROM BillVoucher bv " +
            "WHERE bv.voucher.id = :voucherId AND bv.bill.customer.id = :customerId")
    int countByVoucherIdAndBillCustomerId(
            @Param("voucherId") Integer voucherId,
            @Param("customerId") Integer customerId
    );

    @Query("SELECT COUNT(bv) FROM BillVoucher bv " +
            "WHERE bv.voucher.id = :voucherId AND bv.bill.customer.id = :customerId AND bv.bill.status <> 0 AND bv.bill.status <> 8")
    int countActiveUsageByVoucherAndCustomer(
            @Param("voucherId") Integer voucherId,
            @Param("customerId") Integer customerId
    );

    List<BillVoucher> findByBill_Id(Integer billId);
}