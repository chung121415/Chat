package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.Voucher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;

@Repository
public interface VoucherRepository extends JpaRepository<Voucher, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Voucher v WHERE v.id = :id")
    Optional<Voucher> findByIdWithLock(@Param("id") Integer id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Voucher v WHERE v.code = :code")
    Optional<Voucher> findByCodeWithLock(@Param("code") String code);

    Optional<Voucher> findByCode(String code);

    @Query("SELECT DISTINCT v FROM Voucher v WHERE v.status = 1")
    List<Voucher> findAllActiveVouchers();

    @Query("SELECT DISTINCT v FROM Voucher v " +
            "LEFT JOIN FETCH v.voucherCustomers vc " +
            "LEFT JOIN FETCH vc.customer " +
            "WHERE v.id = :id")
    Optional<Voucher> findByIdWithCustomers(@Param("id") Integer id);

    @Query("SELECT DISTINCT v FROM Voucher v " +
            "LEFT JOIN v.voucherCustomers vc " +
            "WHERE v.status = 1 AND (vc IS NULL OR vc.customer.id = :customerId)")
    List<Voucher> findAllByCustomerOrPublic(@Param("customerId") Integer customerId);
}