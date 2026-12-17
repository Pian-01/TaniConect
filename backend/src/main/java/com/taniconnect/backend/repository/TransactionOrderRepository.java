package com.taniconnect.backend.repository;

import com.taniconnect.backend.entity.TransactionOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.List;

public interface TransactionOrderRepository extends JpaRepository<TransactionOrder, Long> {
    List<TransactionOrder> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);
    List<TransactionOrder> findBySellerIdOrderByCreatedAtDesc(Long sellerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select orderEntity from TransactionOrder orderEntity where orderEntity.id = :id")
    Optional<TransactionOrder> findByIdForUpdate(@Param("id") Long id);
}