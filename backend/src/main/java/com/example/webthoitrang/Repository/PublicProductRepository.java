package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface PublicProductRepository extends JpaRepository<Product, Integer>, JpaSpecificationExecutor<Product> {

}