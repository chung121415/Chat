package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Integer> {
    List<PaymentMethod> findByStatus(Integer status);

    Optional<PaymentMethod> findByName(String name);
}