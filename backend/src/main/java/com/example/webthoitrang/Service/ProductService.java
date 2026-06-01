package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.Product;
import com.example.webthoitrang.Entity.ProductDetail;
import com.example.webthoitrang.Repository.ProductRepository;
import com.example.webthoitrang.Repository.ProductDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductDetailRepository productDetailRepository;

    
    public List<Product> getAllProductsWithTotalQuantity() {
        
        List<Product> products = productRepository.findAll().stream()
                .filter(p -> p.getStatus() == 1)
                .collect(Collectors.toList());

        
        for (Product product : products) {
            
            List<ProductDetail> details = productDetailRepository.findByProductIdAndStatusIn(
                    product.getId(),
                    Arrays.asList(1) 
            );

            if (details.isEmpty()) {
                
                product.setQuantity(0);
                product.setSizes(new HashSet<>());
                product.setColors(new HashSet<>());
                product.setPrices(Collections.singletonMap("default", BigDecimal.ZERO));
                product.setCreatedAt(null); 
                continue;
            }

            
            Set<String> sizes = new HashSet<>();
            Set<String> colors = new HashSet<>();
            BigDecimal defaultPrice = details.get(0).getPrice(); 
            Date earliestCreateDate = details.get(0).getCreateDate(); 

            int totalQuantity = 0;

            for (ProductDetail detail : details) {
                
                if (detail.getSize() != null) {
                    sizes.add(detail.getSize().getName());
                }
                if (detail.getColor() != null) {
                    colors.add(detail.getColor().getName());
                }
                
                totalQuantity += (detail.getQuantity() != null ? detail.getQuantity() : 0);

                
                if (detail.getCreateDate() != null && (earliestCreateDate == null || detail.getCreateDate().before(earliestCreateDate))) {
                    earliestCreateDate = detail.getCreateDate();
                }
            }

            
            product.setQuantity(totalQuantity);
            product.setSizes(sizes);
            product.setColors(colors);
            product.setPrices(Collections.singletonMap("default", defaultPrice));
            product.setCreatedAt(earliestCreateDate);
        }

        return products;
    }

    
    public Product save(Product product) {
        return productRepository.save(product);
    }

    public Product getById(Integer id) {
        return productRepository.findById(id).orElse(null);
    }

    public void delete(Integer id) {
        
        Product product = getById(id);
        if (product != null) {
            product.setStatus(0); 
            productRepository.save(product);
        }
    }

}