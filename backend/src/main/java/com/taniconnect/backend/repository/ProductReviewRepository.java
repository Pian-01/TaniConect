package com.taniconnect.backend.repository;

import com.taniconnect.backend.entity.ProductReview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {
    boolean existsByOrderIdAndReviewerId(Long orderId, Long reviewerId);
    List<ProductReview> findByRevieweeIdOrderByCreatedAtDesc(Long revieweeId);
}
