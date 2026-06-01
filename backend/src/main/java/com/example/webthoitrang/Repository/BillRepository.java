package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.Bill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BillRepository extends JpaRepository<Bill, Integer>, JpaSpecificationExecutor<Bill> {

    @Override
    @EntityGraph(value = "Bill.withCustomerAndStaff")
    Page<Bill> findAll(Specification<Bill> spec, Pageable pageable);

    Bill findTopByOrderByIdDesc();

    Page<Bill> findByStatus(Integer status, Pageable pageable);

    List<Bill> findByStatus(Integer status);

    Bill findByCode(String code);

    List<Bill> findByCustomer_Id(Integer customerId);

    List<Bill> findByCreateDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    List<Bill> findByStaff_Id(Integer staffId);

    Page<Bill> findByPhoneNumberOrderByCreateDateAsc(String phoneNumber, Pageable pageable);

    Page<Bill> findByPhoneNumberOrderByCreateDateDesc(String phoneNumber, Pageable pageable);

    
    @Query("SELECT COALESCE(SUM(b.grandTotal), 0) FROM Bill b WHERE b.status = 5 AND b.createDate BETWEEN :startDate AND :endDate")
    BigDecimal calculateTotalRevenue(LocalDateTime startDate, LocalDateTime endDate);

    
    @Query("SELECT COUNT(b) FROM Bill b WHERE b.status = 1 AND b.orderType = 1 AND b.createDate BETWEEN :startDate AND :endDate")
    Long countNewOrders(LocalDateTime startDate, LocalDateTime endDate);

    
    @Query(value = """
                SELECT FORMAT(b.CreateDate, 'yyyy-MM-dd') AS date, COALESCE(SUM(b.GrandTotal), 0) AS revenue
                FROM Bill b
                WHERE b.Status = 5 AND b.CreateDate BETWEEN :startDate AND :endDate
                GROUP BY FORMAT(b.CreateDate, 'yyyy-MM-dd')
                ORDER BY date desc
            """, nativeQuery = true)
    List<Object[]> getRevenueByDay(LocalDateTime startDate, LocalDateTime endDate);

    
    
    @Query(value = """
                SELECT
                    b.OrderType AS type,
                    COALESCE(SUM(b.GrandTotal), 0) AS revenue
                FROM Bill b
                WHERE b.Status = 5 AND b.CreateDate BETWEEN :startDate AND :endDate
                GROUP BY b.OrderType
            """, nativeQuery = true)
    List<Object[]> getRevenueByOrderType(LocalDateTime startDate, LocalDateTime endDate);

    
    @Query(value = """
                SELECT
                    pm.Name AS paymentName,
                    COALESCE(SUM(b.GrandTotal), 0) AS revenue
                FROM Bill b
                JOIN PaymentMethod pm ON b.PaymentMethodId = pm.Id
                WHERE b.Status = 5 AND b.CreateDate BETWEEN :startDate AND :endDate
                GROUP BY pm.Name
            """, nativeQuery = true)
    List<Object[]> getRevenueByPaymentMethod(LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT COUNT(b) FROM Bill b WHERE b.CustomerId = :customerId AND b.paymentMethodId = :paymentMethodId AND b.status NOT IN (0, 5, 7, 8)")
    long countActiveCodBills(@Param("customerId") Integer customerId,
            @Param("paymentMethodId") Integer paymentMethodId);

    @Query("SELECT b FROM Bill b LEFT JOIN FETCH b.paymentMethod pm WHERE (b.createDate BETWEEN :startDate AND :endDate) OR (b.updateDate BETWEEN :startDate AND :endDate)")
    List<Bill> findBillsForStatistics(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}