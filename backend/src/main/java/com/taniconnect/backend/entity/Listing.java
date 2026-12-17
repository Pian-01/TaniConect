package com.taniconnect.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "listings")
public class Listing {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name="post_id", nullable=false) private Long postId;
    @Column(name="farmer_id", nullable=false) private Long farmerId;
    @Column(name="commodity_id", nullable=false) private Long commodityId;
    @Column(nullable=false, precision=15, scale=2) private BigDecimal quantity;
    @Column(nullable=false, length=30) private String unit;
    @Column(nullable=false, precision=15, scale=2) private BigDecimal price;
    @Column(columnDefinition="TEXT") private String description;
    @Column(nullable=false, length=20) private String status = "AVAILABLE";
    @Column(columnDefinition="TEXT") private String location;
    @Column(name="created_at", insertable=false, updatable=false) private LocalDateTime createdAt;
    @Column(name="updated_at", insertable=false, updatable=false) private LocalDateTime updatedAt;
    public Long getId(){return id;} public Long getFarmerId(){return farmerId;}
    public Long getCommodityId(){return commodityId;} public BigDecimal getQuantity(){return quantity;}
    public void setQuantity(BigDecimal v){quantity=v;} public String getUnit(){return unit;}
    public BigDecimal getPrice(){return price;} public String getStatus(){return status;}
    public void setStatus(String v){status=v;}
}
