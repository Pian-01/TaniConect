package com.taniconnect.backend.repository;

import com.taniconnect.backend.entity.TransactionOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionOrderRepository extends JpaRepository<TransactionOrder, Long> {
    List<TransactionOrder> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);
    List<TransactionOrder> findBySellerIdOrderByCreatedAtDesc(Long sellerId);
}