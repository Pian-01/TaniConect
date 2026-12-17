package com.taniconnect.backend.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="messages")
public class Message {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="conversation_id",nullable=false) private Long conversationId;
 @Column(name="sender_id",nullable=false) private Long senderId;
 @Column(columnDefinition="TEXT") private String content;
 @Column(name="message_type",nullable=false) private String messageType="TEXT";
 @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
 @Column(name="updated_at") private LocalDateTime updatedAt;
 @Column(name="deleted_at") private LocalDateTime deletedAt;
 @PrePersist protected void onCreate(){if(createdAt==null)createdAt=LocalDateTime.now();if(updatedAt==null)updatedAt=LocalDateTime.now();}
 @PreUpdate protected void onUpdate(){updatedAt=LocalDateTime.now();}
 public Long getId(){return id;} public Long getConversationId(){return conversationId;} public Long getSenderId(){return senderId;}
 public String getContent(){return content;} public String getMessageType(){return messageType;} public LocalDateTime getCreatedAt(){return createdAt;}
 public LocalDateTime getDeletedAt(){return deletedAt;}
 public void setConversationId(Long v){conversationId=v;} public void setSenderId(Long v){senderId=v;}
 public void setContent(String v){content=v;} public void setMessageType(String v){messageType=v;}
 public void setUpdatedAt(LocalDateTime v){updatedAt=v;} public void setDeletedAt(LocalDateTime v){deletedAt=v;}
}
