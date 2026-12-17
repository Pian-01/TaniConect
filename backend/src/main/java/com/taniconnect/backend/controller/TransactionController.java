package com.taniconnect.backend.controller;

import com.taniconnect.backend.dto.*;
import com.taniconnect.backend.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/requests")
    public ResponseEntity<PurchaseRequestResponse> createRequest(
            Authentication authentication,
            @Valid @RequestBody PurchaseRequestCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.createRequest(authentication.getName(), request));
    }

    @GetMapping("/requests/open")
    public List<PurchaseRequestResponse> getOpenRequests() {
        return transactionService.getOpenRequests();
    }

    @GetMapping("/requests/mine")
    public List<PurchaseRequestResponse> getMyRequests(Authentication authentication) {
        return transactionService.getMyRequests(authentication.getName());
    }

    @PostMapping("/requests/{requestId}/offers")
    public ResponseEntity<PurchaseRequestOfferResponse> createOffer(
            Authentication authentication,
            @PathVariable Long requestId,
            @Valid @RequestBody PurchaseRequestOfferCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                transactionService.createOffer(authentication.getName(), requestId, request)
        );
    }

    @PatchMapping("/requests/{requestId}/cancel")
    public PurchaseRequestResponse cancelRequest(
            Authentication authentication,
            @PathVariable Long requestId
    ) {
        return transactionService.cancelRequest(authentication.getName(), requestId);
    }

    @PatchMapping("/requests/{requestId}/offers/{offerId}/withdraw")
    public PurchaseRequestOfferResponse withdrawOffer(
            Authentication authentication,
            @PathVariable Long requestId,
            @PathVariable Long offerId
    ) {
        return transactionService.withdrawOffer(authentication.getName(), requestId, offerId);
    }

    @GetMapping("/requests/{requestId}/offers")
    public List<PurchaseRequestOfferResponse> getOffers(
            Authentication authentication,
            @PathVariable Long requestId
    ) {
        return transactionService.getOffers(authentication.getName(), requestId);
    }

    @PostMapping("/requests/{requestId}/offers/{offerId}/accept")
    public TransactionOrderResponse acceptOffer(
            Authentication authentication,
            @PathVariable Long requestId,
            @PathVariable Long offerId
    ) {
        return transactionService.acceptOffer(authentication.getName(), requestId, offerId);
    }

    @GetMapping("/orders/mine")
    public List<TransactionOrderResponse> getMyOrders(Authentication authentication) {
        return transactionService.getMyOrders(authentication.getName());
    }

    @PostMapping("/orders/listing")
    public ResponseEntity<TransactionOrderResponse> createListingOrder(
            Authentication authentication,
            @Valid @RequestBody ListingOrderCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                transactionService.createListingOrder(authentication.getName(), request)
        );
    }

    @GetMapping("/orders/{orderId}")
    public TransactionOrderDetailResponse getOrderDetail(
            Authentication authentication,
            @PathVariable Long orderId
    ) {
        return transactionService.getOrderDetail(authentication.getName(), orderId);
    }

    @PatchMapping("/orders/{orderId}/status")
    public TransactionOrderResponse updateOrderStatus(
            Authentication authentication,
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request
    ) {
        return transactionService.updateOrderStatus(authentication.getName(), orderId, request.status());
    }

    @PostMapping("/orders/{orderId}/reviews")
    public ResponseEntity<ProductReviewResponse> createProductReview(
            Authentication authentication,
            @PathVariable Long orderId,
            @Valid @RequestBody ProductReviewCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                transactionService.createProductReview(authentication.getName(), orderId, request)
        );
    }

    @GetMapping("/sellers/{sellerId}/reviews")
    public List<ProductReviewResponse> getSellerReviews(@PathVariable Long sellerId) {
        return transactionService.getReviewsForSeller(sellerId);
    }
}