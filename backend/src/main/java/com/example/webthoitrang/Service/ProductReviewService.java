package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.ProductReview;
import com.example.webthoitrang.Repository.ProductReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Arrays;

@Service
public class ProductReviewService {

    @Autowired
    private ProductReviewRepository reviewRepository;

    public Map<String, Object> getReviewsAndStatsByProductId(Integer productId) {

        
        List<ProductReview> dbReviews = reviewRepository.findByProductId(productId);

        
        List<Map<String, Object>> reviews = mapReviewsToResponse(dbReviews);

        
        Map<String, Object> stats = calculateReviewStats(reviews);

        
        Map<String, Object> response = new HashMap<>();
        response.put("reviews", reviews);
        response.put("reviewStats", stats);

        return response;
    }

    private List<Map<String, Object>> mapReviewsToResponse(List<ProductReview> dbReviews) {
        
        return dbReviews.stream().map(pr -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", pr.getId());
            
            map.put("author", pr.getCustomer() != null ? pr.getCustomer().getName() : "Khách hàng ẩn danh");
            map.put("isVerified", pr.getIsVerified());
            map.put("rating", pr.getRating());
            map.put("date", pr.getReviewDate());
            map.put("title", pr.getTitle());
            map.put("body", pr.getContent());
            return map;
        }).collect(Collectors.toList());
    }

    
    private Map<String, Object> calculateReviewStats(List<Map<String, Object>> reviews) {
        Map<String, Object> stats = new HashMap<>();

        if (reviews.isEmpty()) {
            stats.put("average", 0.0);
            stats.put("totalReviews", 0);
            stats.put("breakdown", Arrays.asList());
            return stats;
        }

        
        int totalReviews = reviews.size();
        double totalRating = 0;
        Map<Integer, Long> countByRating = reviews.stream()
                .collect(Collectors.groupingBy(r -> (Integer) r.get("rating"), Collectors.counting()));

        for (int i = 1; i <= 5; i++) {
            totalRating += i * countByRating.getOrDefault(i, 0L);
        }

        double average = totalRating / totalReviews;

        
        List<Map<String, Object>> breakdown = Arrays.asList(5, 4, 3, 2, 1).stream()
                .map(star -> {
                    long count = countByRating.getOrDefault(star, 0L);
                    double percentage = (double) count * 100 / totalReviews;

                    Map<String, Object> item = new HashMap<>();
                    item.put("stars", star);
                    item.put("count", count);
                    item.put("percentage", Math.round(percentage));
                    return item;
                }).collect(Collectors.toList());

        
        stats.put("average", Math.round(average * 10.0) / 10.0); 
        stats.put("totalReviews", totalReviews);
        stats.put("breakdown", breakdown);

        return stats;
    }
}