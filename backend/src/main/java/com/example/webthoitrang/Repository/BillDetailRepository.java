package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.BillDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface BillDetailRepository extends JpaRepository<BillDetail, Integer> {
    List<BillDetail> findByBillId(Integer billId);

    List<BillDetail> findByProductDetailId(Integer productDetailId);

    boolean existsByProductDetailId(Integer productDetailId);

    
    @Query(value = """
                SELECT
                    p.Name AS productName,
                    SUM(bd.Quantity) AS totalSold
                FROM BillDetail bd
                JOIN Bill b ON bd.BillId = b.Id
                JOIN ProductDetail pd ON bd.ProductDetailId = pd.Id
                JOIN Product p ON pd.ProductId = p.Id
                WHERE b.Status = 5
                GROUP BY p.Name
                ORDER BY totalSold DESC
                OFFSET 0 ROWS
                FETCH NEXT :limit ROWS ONLY
            """, nativeQuery = true)
    List<Map<String, Object>> findTopSellingProducts(int limit);
}