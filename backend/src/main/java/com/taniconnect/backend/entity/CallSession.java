package com.taniconnect.backend.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="call_sessions")
public class CallSession {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="conversation_id",nullable=false) private Long conversationId;
 @Column(name="initiator_id",nullable=false) private Long initiatorId;
 @Column(name="call_type",nullable=false) private String callType;
 @Column(nullable=false) private String status="RINGING";
 @Column(name="started_at") private LocalDateTime startedAt;
 @Column(name="ended_at") private LocalDateTime endedAt;
 @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
 @PrePersist protected void onCreate(){if(createdAt==null)createdAt=LocalDateTime.now();}
 public Long getId(){return id;} public Long getConversationId(){return conversationId;} public Long getInitiatorId(){return initiatorId;}
 public String getCallType(){return callType;} public String getStatus(){return status;} public LocalDateTime getCreatedAt(){return createdAt;}
 public void setConversationId(Long v){conversationId=v;} public void setInitiatorId(Long v){initiatorId=v;}
 public void setCallType(String v){callType=v;} public void setStatus(String v){status=v;}
 public void setStartedAt(LocalDateTime v){startedAt=v;} public void setEndedAt(LocalDateTime v){endedAt=v;}
}
