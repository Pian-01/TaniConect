package com.taniconnect.backend.repository;

import com.taniconnect.backend.entity.PurchaseRequestOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PurchaseRequestOfferRepository extends JpaRepository<PurchaseRequestOffer, Long> {
    List<PurchaseRequestOffer> findByRequestIdOrderByCreatedAtDesc(Long requestId);
    List<PurchaseRequestOffer> findByFarmerIdOrderByCreatedAtDesc(Long farmerId);
    Optional<PurchaseRequestOffer> findByIdAndRequestId(Long id, Long requestId);
    boolean existsByRequestIdAndFarmerId(Long requestId, Long farmerId);
}