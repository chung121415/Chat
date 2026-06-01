package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.ProductDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

@Repository
public interface ProductDetailRepository extends JpaRepository<ProductDetail, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT pd FROM ProductDetail pd WHERE pd.id = :id")
    Optional<ProductDetail> findByIdWithLock(@Param("id") Integer id);

    List<ProductDetail> findByProductIdAndStatusIn(Integer productId, List<Integer> statuses);

    List<ProductDetail> findByStatus(Integer status);

    @Query("SELECT SUM(pd.quantity) FROM ProductDetail pd WHERE pd.product.id = :productId AND pd.status IN (1, 2)")
    Integer sumQuantityByProductId(Integer productId);

    @Query("SELECT DISTINCT pd FROM ProductDetail pd " +
            "LEFT JOIN FETCH pd.product p " +
            "LEFT JOIN FETCH p.brand " +
            "LEFT JOIN FETCH pd.size " +
            "LEFT JOIN FETCH pd.color " +
            "LEFT JOIN FETCH pd.images " +
            "WHERE pd.status = 1")
    List<ProductDetail> findAllActiveForPOS();

    
    @Query("SELECT COUNT(pd) FROM ProductDetail pd WHERE pd.quantity >= 0 AND pd.quantity < :threshold AND pd.status = 1")
    Long countLowStock(int threshold);

    
    @Query("SELECT pd FROM ProductDetail pd JOIN FETCH pd.product p JOIN FETCH pd.color JOIN FETCH pd.size WHERE pd.quantity >= 0 AND pd.quantity < :threshold AND pd.status = 1")
    List<ProductDetail> findLowStockItems(int threshold);
}