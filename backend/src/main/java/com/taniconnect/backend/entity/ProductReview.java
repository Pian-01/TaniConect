package com.taniconnect.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="product_reviews")
public class ProductReview {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="order_id", nullable=false) private Long orderId;
    @Column(name="reviewer_id", nullable=false) private Long reviewerId;
    @Column(name="reviewee_id", nullable=false) private Long revieweeId;
    @Column(nullable=false) private Short rating;
    @Column(columnDefinition="TEXT") private String comment;
    @Column(name="created_at", nullable=false, updatable=false) private LocalDateTime createdAt;
    @PrePersist protected void onCreate() { if (createdAt == null) createdAt = LocalDateTime.now(); }
    public Long getId(){return id;} public Long getOrderId(){return orderId;}
    public Long getReviewerId(){return reviewerId;} public Long getRevieweeId(){return revieweeId;}
    public Short getRating(){return rating;} public String getComment(){return comment;} public LocalDateTime getCreatedAt(){return createdAt;}
    public void setOrderId(Long v){orderId=v;} public void setReviewerId(Long v){reviewerId=v;}
    public void setRevieweeId(Long v){revieweeId=v;} public void setRating(Short v){rating=v;}
    public void setComment(String v){comment=v;}
}
