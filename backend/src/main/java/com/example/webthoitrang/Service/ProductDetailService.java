package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.ProductDetail;
import com.example.webthoitrang.Repository.ProductDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;

@Service
public class ProductDetailService {
    @Autowired
    private ProductDetailRepository repo;

    public List<ProductDetail> getAll() {
        List<ProductDetail> details = repo.findAllActiveForPOS();

        for (ProductDetail detail : details) {
            String imageUrl = null;

            if (detail.getImages() != null && !detail.getImages().isEmpty()) {
                imageUrl = detail.getImages().get(0).getName();
            }

            if (imageUrl == null && detail.getProduct() != null) {
                imageUrl = detail.getProduct().getImageUrl();
            }

            detail.setPrimaryImageUrl(imageUrl);
        }

        return details;
    }

    public ProductDetail getById(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public ProductDetail save(ProductDetail productDetail) {
        return repo.save(productDetail);
    }

    public List<ProductDetail> getByProductId(Integer productId) {
        List<Integer> validStatuses = Arrays.asList(1, 2);
        return repo.findByProductIdAndStatusIn(productId, validStatuses);
    }

    @Transactional
    public List<ProductDetail> saveAll(List<ProductDetail> productDetails) {
        return repo.saveAll(productDetails);
    }

    @Transactional
    public ProductDetail softDelete(Integer id) {
        ProductDetail productDetail = repo.findById(id).orElse(null);
        if (productDetail != null) {
            productDetail.setStatus(3);
            return repo.save(productDetail);
        }
        return null;
    }

    public List<ProductDetail> getLowStockDetail(int threshold) {
        List<ProductDetail> lowStockItems = repo.findLowStockItems(threshold);
        return lowStockItems;
    }
}