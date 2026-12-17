package com.taniconnect.backend.service;

import com.taniconnect.backend.dto.*;
import com.taniconnect.backend.entity.*;
import com.taniconnect.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class TransactionService {
    private final PurchaseRequestRepository requestRepository;
    private final PurchaseRequestOfferRepository offerRepository;
    private final TransactionOrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final ListingRepository listingRepository;
    private final ProductReviewRepository productReviewRepository;

    public TransactionService(
            PurchaseRequestRepository requestRepository,
            PurchaseRequestOfferRepository offerRepository,
            TransactionOrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            UserRepository userRepository,
            NotificationService notificationService,
            ListingRepository listingRepository,
            ProductReviewRepository productReviewRepository
    ) {
        this.requestRepository = requestRepository;
        this.offerRepository = offerRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.listingRepository = listingRepository;
        this.productReviewRepository = productReviewRepository;
    }

    @Transactional
    public PurchaseRequestResponse createRequest(String username, PurchaseRequestCreateRequest input) {
        User buyer = getUser(username);
        requireRole(buyer, "BUYER");
        validateText(input.description(), 5000, "Deskripsi maksimal 5000 karakter");

        PurchaseRequest request = new PurchaseRequest();
        request.setBuyerId(buyer.getId());
        request.setCommodityId(input.commodityId());
        request.setQuantity(input.quantity());
        request.setUnit(input.unit().trim());
        request.setTargetPrice(input.targetPrice());
        request.setDescription(input.description() == null ? null : input.description().trim());
        return toResponse(requestRepository.save(request));
    }


    @Transactional
    public TransactionOrderResponse createListingOrder(String username, ListingOrderCreateRequest input) {
        User buyer = getUser(username);
        requireRole(buyer, "BUYER");
        Listing listing = listingRepository.findByIdForUpdate(input.listingId())
                .orElseThrow(() -> new IllegalArgumentException("Listing tidak ditemukan"));
        if (!"AVAILABLE".equals(listing.getStatus())) {
            throw new IllegalArgumentException("Listing tidak tersedia");
        }
        if (listing.getFarmerId().equals(buyer.getId())) {
            throw new IllegalArgumentException("Kamu tidak dapat membeli listing sendiri");
        }
        if (input.quantity().compareTo(listing.getQuantity()) > 0) {
            throw new IllegalArgumentException("Stok listing tidak mencukupi");
        }

        BigDecimal total = listing.getPrice().multiply(input.quantity());
        TransactionOrder order = new TransactionOrder();
        order.setBuyerId(buyer.getId());
        order.setSellerId(listing.getFarmerId());
        order.setOrderSource("LISTING");
        order.setTotalAmount(total);
        order.setStatus("PENDING");
        order.setPaymentStatus("UNPAID");
        order.setShippingAddress(input.shippingAddress());
        order.setNotes(input.notes());
        TransactionOrder saved = orderRepository.save(order);

        OrderItem item = new OrderItem();
        item.setOrderId(saved.getId());
        item.setListingId(listing.getId());
        item.setCommodityId(listing.getCommodityId());
        item.setQuantity(input.quantity());
        item.setUnit(listing.getUnit());
        item.setPriceSnapshot(listing.getPrice());
        item.setSubtotal(total);
        orderItemRepository.save(item);

        BigDecimal remaining = listing.getQuantity().subtract(input.quantity());
        listing.setQuantity(remaining);
        if (remaining.compareTo(BigDecimal.ZERO) == 0) listing.setStatus("SOLD_OUT");
        listingRepository.save(listing);

        notificationService.createNotification(
                listing.getFarmerId(), "Pesanan listing baru",
                "Listingmu dipesan. Pesanan #" + saved.getId() + " menunggu konfirmasi.",
                "NEW_ORDER", saved.getId(), "ORDER"
        );
        return toResponse(saved);
    }

    @Transactional
    public ProductReviewResponse createProductReview(String username, Long orderId, ProductReviewCreateRequest input) {
        User buyer = getUser(username);
        TransactionOrder order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Pesanan tidak ditemukan"));
        if (!order.getBuyerId().equals(buyer.getId())) {
            throw new IllegalArgumentException("Hanya pembeli pada pesanan ini yang dapat memberi ulasan");
        }
        if (!"COMPLETED".equals(order.getStatus())) {
            throw new IllegalArgumentException("Ulasan hanya dapat diberikan setelah pesanan selesai");
        }
        if (productReviewRepository.existsByOrderIdAndReviewerId(orderId, buyer.getId())) {
            throw new IllegalArgumentException("Kamu sudah memberikan ulasan untuk pesanan ini");
        }
        ProductReview review = new ProductReview();
        review.setOrderId(orderId);
        review.setReviewerId(buyer.getId());
        review.setRevieweeId(order.getSellerId());
        review.setRating(input.rating());
        review.setComment(input.comment() == null ? null : input.comment().trim());
        ProductReview saved = productReviewRepository.save(review);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ProductReviewResponse> getReviewsForSeller(Long sellerId) {
        return productReviewRepository.findByRevieweeIdOrderByCreatedAtDesc(sellerId)
                .stream().map(this::toResponse).toList();
    }

    private ProductReviewResponse toResponse(ProductReview review) {
        return new ProductReviewResponse(
                review.getId(), review.getOrderId(), review.getReviewerId(),
                review.getRevieweeId(), review.getRating(), review.getComment(), review.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<PurchaseRequestResponse> getOpenRequests() {
        return requestRepository.findByStatusOrderByCreatedAtDesc("OPEN")
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<PurchaseRequestResponse> getMyRequests(String username) {
        User buyer = getUser(username);
        return requestRepository.findByBuyerIdOrderByCreatedAtDesc(buyer.getId())
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public PurchaseRequestOfferResponse createOffer(
            String username, Long requestId, PurchaseRequestOfferCreateRequest input
    ) {
        User farmer = getUser(username);
        requireRole(farmer, "FARMER");
        PurchaseRequest request = requestRepository.findByIdForUpdate(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Permintaan pembelian tidak ditemukan"));

        if (!"OPEN".equals(request.getStatus())) {
            throw new IllegalArgumentException("Permintaan pembelian sudah tidak terbuka");
        }
        if (request.getBuyerId().equals(farmer.getId())) {
            throw new IllegalArgumentException("Kamu tidak dapat menawarkan produk pada permintaan sendiri");
        }
        if (input.quantity().compareTo(request.getQuantity()) != 0) {
            throw new IllegalArgumentException("Jumlah penawaran harus sama dengan jumlah yang diminta");
        }
        validateText(input.message(), 5000, "Pesan maksimal 5000 karakter");

        if (offerRepository.existsByRequestIdAndFarmerId(requestId, farmer.getId())) {
            throw new IllegalArgumentException("Kamu sudah pernah mengirim penawaran untuk permintaan ini");
        }

        PurchaseRequestOffer offer = new PurchaseRequestOffer();
        offer.setRequestId(requestId);
        offer.setFarmerId(farmer.getId());
        offer.setOfferedPrice(input.offeredPrice());
        offer.setQuantity(input.quantity());
        offer.setMessage(input.message() == null ? null : input.message().trim());
        PurchaseRequestOffer saved = offerRepository.save(offer);

        notificationService.createNotification(
                request.getBuyerId(),
                "Penawaran baru",
                farmer.getUsername() + " mengirim penawaran pada permintaan pembelianmu.",
                "NEW_OFFER",
                requestId,
                "PURCHASE_REQUEST"
        );
        return toResponse(saved);
    }

    @Transactional
    public PurchaseRequestResponse cancelRequest(String username, Long requestId) {
        User buyer = getUser(username);
        requireRole(buyer, "BUYER");
        PurchaseRequest request = requestRepository.findByIdForUpdate(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Permintaan pembelian tidak ditemukan"));

        if (!request.getBuyerId().equals(buyer.getId())) {
            throw new IllegalArgumentException("Hanya pembuat permintaan yang dapat membatalkan");
        }
        if (!"OPEN".equals(request.getStatus())) {
            throw new IllegalArgumentException("Hanya permintaan berstatus OPEN yang dapat dibatalkan");
        }

        request.setStatus("CANCELLED");
        requestRepository.save(request);

        List<PurchaseRequestOffer> offers = offerRepository.findByRequestIdOrderByCreatedAtDesc(requestId);
        for (PurchaseRequestOffer offer : offers) {
            if ("PENDING".equals(offer.getStatus())) {
                offer.setStatus("REJECTED");
                notificationService.createNotification(
                        offer.getFarmerId(),
                        "Permintaan dibatalkan",
                        "Permintaan pembelian #" + requestId + " telah dibatalkan oleh pembeli.",
                        "REQUEST_CANCELLED",
                        requestId,
                        "PURCHASE_REQUEST"
                );
            }
        }
        offerRepository.saveAll(offers);
        return toResponse(request);
    }

    @Transactional
    public PurchaseRequestOfferResponse withdrawOffer(String username, Long requestId, Long offerId) {
        User farmer = getUser(username);
        requireRole(farmer, "FARMER");
        PurchaseRequest request = requestRepository.findByIdForUpdate(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Permintaan pembelian tidak ditemukan"));
        if (!"OPEN".equals(request.getStatus())) {
            throw new IllegalArgumentException("Penawaran hanya dapat ditarik saat permintaan masih OPEN");
        }

        PurchaseRequestOffer offer = offerRepository.findByIdAndRequestId(offerId, requestId)
                .orElseThrow(() -> new IllegalArgumentException("Penawaran tidak ditemukan"));
        if (!offer.getFarmerId().equals(farmer.getId())) {
            throw new IllegalArgumentException("Kamu hanya dapat menarik penawaran milik sendiri");
        }
        if (!"PENDING".equals(offer.getStatus())) {
            throw new IllegalArgumentException("Hanya penawaran PENDING yang dapat ditarik");
        }

        offer.setStatus("WITHDRAWN");
        return toResponse(offerRepository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<PurchaseRequestOfferResponse> getOffers(String username, Long requestId) {
        User buyer = getUser(username);
        requireRole(buyer, "BUYER");
        PurchaseRequest request = getRequest(requestId);
        if (!request.getBuyerId().equals(buyer.getId())) {
            throw new IllegalArgumentException("Hanya pembuat permintaan yang dapat melihat penawaran");
        }
        return offerRepository.findByRequestIdOrderByCreatedAtDesc(requestId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public TransactionOrderResponse acceptOffer(String username, Long requestId, Long offerId) {
        User buyer = getUser(username);
        requireRole(buyer, "BUYER");
        PurchaseRequest request = requestRepository.findByIdForUpdate(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Permintaan pembelian tidak ditemukan"));

        if (!request.getBuyerId().equals(buyer.getId())) {
            throw new IllegalArgumentException("Hanya pembuat permintaan yang dapat menerima penawaran");
        }
        if (!"OPEN".equals(request.getStatus())) {
            throw new IllegalArgumentException("Permintaan ini sudah diproses");
        }

        PurchaseRequestOffer accepted = offerRepository.findByIdAndRequestId(offerId, requestId)
                .orElseThrow(() -> new IllegalArgumentException("Penawaran tidak ditemukan"));
        if (!"PENDING".equals(accepted.getStatus())) {
            throw new IllegalArgumentException("Penawaran ini tidak lagi tersedia");
        }

        accepted.setStatus("ACCEPTED");
        offerRepository.save(accepted);

        List<PurchaseRequestOffer> otherOffers =
                offerRepository.findByRequestIdOrderByCreatedAtDesc(requestId);
        otherOffers.stream()
                .filter(offer -> !offer.getId().equals(accepted.getId()))
                .filter(offer -> "PENDING".equals(offer.getStatus()))
                .forEach(offer -> offer.setStatus("REJECTED"));
        offerRepository.saveAll(otherOffers);

        request.setStatus("IN_PROGRESS");
        requestRepository.save(request);

        BigDecimal total = accepted.getOfferedPrice().multiply(accepted.getQuantity());
        TransactionOrder order = new TransactionOrder();
        order.setBuyerId(buyer.getId());
        order.setSellerId(accepted.getFarmerId());
        order.setOrderSource("REQUEST");
        order.setRequestId(request.getId());
        order.setAcceptedOfferId(accepted.getId());
        order.setTotalAmount(total);
        order.setStatus("PENDING");
        order.setPaymentStatus("UNPAID");
        TransactionOrder savedOrder = orderRepository.save(order);

        OrderItem item = new OrderItem();
        item.setOrderId(savedOrder.getId());
        item.setCommodityId(request.getCommodityId());
        item.setQuantity(accepted.getQuantity());
        item.setUnit(request.getUnit());
        item.setPriceSnapshot(accepted.getOfferedPrice());
        item.setSubtotal(total);
        orderItemRepository.save(item);

        notificationService.createNotification(
                accepted.getFarmerId(),
                "Penawaran diterima",
                "Penawaranmu telah diterima. Pesanan #" + savedOrder.getId() + " telah dibuat.",
                "OFFER_ACCEPTED",
                savedOrder.getId(),
                "ORDER"
        );
        return toResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<TransactionOrderResponse> getMyOrders(String username) {
        User user = getUser(username);
        List<TransactionOrderResponse> result = new ArrayList<>();
        orderRepository.findByBuyerIdOrderByCreatedAtDesc(user.getId())
                .stream().map(this::toResponse).forEach(result::add);
        orderRepository.findBySellerIdOrderByCreatedAtDesc(user.getId())
                .stream().map(this::toResponse).forEach(result::add);
        result.sort(Comparator.comparing(
                TransactionOrderResponse::createdAt,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));
        return result;
    }


    @Transactional(readOnly = true)
    public TransactionOrderDetailResponse getOrderDetail(String username, Long orderId) {
        User user = getUser(username);
        TransactionOrder order = getOrder(orderId);
        if (!order.getBuyerId().equals(user.getId()) && !order.getSellerId().equals(user.getId())) {
            throw new IllegalArgumentException("Kamu tidak memiliki akses ke pesanan ini");
        }
        List<OrderItemResponse> items = orderItemRepository.findByOrderId(orderId).stream()
                .map(item -> new OrderItemResponse(
                        item.getId(), item.getListingId(), item.getCommodityId(),
                        item.getQuantity(), item.getUnit(), item.getPriceSnapshot(), item.getSubtotal()
                )).toList();
        return new TransactionOrderDetailResponse(toResponse(order), items);
    }

    @Transactional
    public TransactionOrderResponse updateOrderStatus(String username, Long orderId, String newStatus) {
        User user = getUser(username);
        TransactionOrder order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Pesanan tidak ditemukan"));
        boolean isBuyer = order.getBuyerId().equals(user.getId());
        boolean isSeller = order.getSellerId().equals(user.getId());
        if (!isBuyer && !isSeller) {
            throw new IllegalArgumentException("Kamu tidak memiliki akses ke pesanan ini");
        }

        String current = order.getStatus();
        boolean allowed = false;
        if (isSeller && "PENDING".equals(current) && "CONFIRMED".equals(newStatus)) allowed = true;
        if (isSeller && "CONFIRMED".equals(current) && "PROCESSING".equals(newStatus)) allowed = true;
        if (isSeller && "PROCESSING".equals(current) && "SHIPPED".equals(newStatus)) allowed = true;
        if (isBuyer && "SHIPPED".equals(current) && "COMPLETED".equals(newStatus)) allowed = true;
        if ((isBuyer || isSeller) && ("PENDING".equals(current) || "CONFIRMED".equals(current))
                && "CANCELLED".equals(newStatus)) allowed = true;
        if (!allowed) {
            throw new IllegalArgumentException("Perubahan status pesanan tidak diizinkan: " + current + " -> " + newStatus);
        }

        order.setStatus(newStatus);
        TransactionOrder saved = orderRepository.save(order);

        if ("CANCELLED".equals(newStatus)) {
            if ("LISTING".equals(order.getOrderSource())) {
                for (OrderItem item : orderItemRepository.findByOrderId(orderId)) {
                    if (item.getListingId() != null) {
                        Listing listing = listingRepository.findByIdForUpdate(item.getListingId())
                                .orElseThrow(() -> new IllegalArgumentException("Listing pesanan tidak ditemukan"));
                        listing.setQuantity(listing.getQuantity().add(item.getQuantity()));
                        listing.setStatus("AVAILABLE");
                        listingRepository.save(listing);
                    }
                }
            }
            if (order.getRequestId() != null) {
                PurchaseRequest request = requestRepository.findByIdForUpdate(order.getRequestId())
                        .orElseThrow(() -> new IllegalArgumentException("Permintaan pembelian tidak ditemukan"));
                request.setStatus("CANCELLED");
                requestRepository.save(request);
            }
        }

        if ("COMPLETED".equals(newStatus) && order.getRequestId() != null) {
            PurchaseRequest request = requestRepository.findByIdForUpdate(order.getRequestId())
                    .orElseThrow(() -> new IllegalArgumentException("Permintaan pembelian tidak ditemukan"));
            request.setStatus("FULFILLED");
            requestRepository.save(request);
        }

        Long recipientId = isBuyer ? order.getSellerId() : order.getBuyerId();
        notificationService.createNotification(
                recipientId,
                "Status pesanan diperbarui",
                "Pesanan #" + order.getId() + " berubah menjadi " + newStatus + ".",
                "ORDER_STATUS",
                order.getId(),
                "ORDER"
        );
        return toResponse(saved);
    }

    private TransactionOrder getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pesanan tidak ditemukan"));
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User tidak ditemukan"));
    }

    private void requireRole(User user, String expectedRole) {
        boolean allowed = user.getUserRoles().stream()
                .anyMatch(userRole -> expectedRole.equalsIgnoreCase(userRole.getRole().getName()));
        if (!allowed) {
            throw new IllegalArgumentException("Fitur ini hanya dapat digunakan oleh role " + expectedRole);
        }
    }

    private PurchaseRequest getRequest(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Permintaan pembelian tidak ditemukan"));
    }

    private void validateText(String value, int max, String message) {
        if (value != null && value.length() > max) {
            throw new IllegalArgumentException(message);
        }
    }

    private PurchaseRequestResponse toResponse(PurchaseRequest request) {
        return new PurchaseRequestResponse(
                request.getId(), request.getBuyerId(), request.getCommodityId(),
                request.getQuantity(), request.getUnit(), request.getTargetPrice(),
                request.getDescription(), request.getStatus(),
                request.getCreatedAt(), request.getUpdatedAt()
        );
    }

    private PurchaseRequestOfferResponse toResponse(PurchaseRequestOffer offer) {
        return new PurchaseRequestOfferResponse(
                offer.getId(), offer.getRequestId(), offer.getFarmerId(),
                offer.getOfferedPrice(), offer.getQuantity(), offer.getMessage(),
                offer.getStatus(), offer.getCreatedAt(), offer.getUpdatedAt()
        );
    }

    private TransactionOrderResponse toResponse(TransactionOrder order) {
        return new TransactionOrderResponse(
                order.getId(), order.getBuyerId(), order.getSellerId(),
                order.getOrderSource(), order.getRequestId(), order.getAcceptedOfferId(),
                order.getTotalAmount(), order.getStatus(), order.getPaymentStatus(),
                order.getShippingAddress(), order.getNotes(),
                order.getCreatedAt(), order.getUpdatedAt()
        );
    }
}