package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.BillHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BillHistoryRepository extends JpaRepository<BillHistory,Integer> {
    List<BillHistory> findByBill_Id(Integer billId);
}
