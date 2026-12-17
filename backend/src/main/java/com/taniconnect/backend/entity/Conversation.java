package com.taniconnect.backend.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="conversations")
public class Conversation {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="conversation_type",nullable=false) private String conversationType="PRIVATE";
 @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
 @PrePersist protected void onCreate(){if(createdAt==null)createdAt=LocalDateTime.now();}
 public Long getId(){return id;} public String getConversationType(){return conversationType;}
 public void setConversationType(String v){conversationType=v;} public LocalDateTime getCreatedAt(){return createdAt;}
}
