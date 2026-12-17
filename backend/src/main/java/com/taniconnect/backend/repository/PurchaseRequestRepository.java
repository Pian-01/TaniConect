package com.taniconnect.backend.repository;

import com.taniconnect.backend.entity.PurchaseRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PurchaseRequestRepository extends JpaRepository<PurchaseRequest, Long> {
    List<PurchaseRequest> findByStatusOrderByCreatedAtDesc(String status);
    List<PurchaseRequest> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);
    Optional<PurchaseRequest> findByIdAndBuyerId(Long id, Long buyerId);
}