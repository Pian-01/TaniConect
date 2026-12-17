package com.taniconnect.backend.repository;

import com.taniconnect.backend.entity.PurchaseRequest;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PurchaseRequestRepository extends JpaRepository<PurchaseRequest, Long> {
    List<PurchaseRequest> findByStatusOrderByCreatedAtDesc(String status);
    List<PurchaseRequest> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);
    Optional<PurchaseRequest> findByIdAndBuyerId(Long id, Long buyerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select request from PurchaseRequest request where request.id = :id")
    Optional<PurchaseRequest> findByIdForUpdate(@Param("id") Long id);
}
