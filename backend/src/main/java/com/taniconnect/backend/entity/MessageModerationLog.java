package com.taniconnect.backend.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="message_moderation_logs")
public class MessageModerationLog {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="message_id",nullable=false) private Long messageId;
 @Column(name="moderator_id") private Long moderatorId;
 @Column(nullable=false) private String action;
 @Column(columnDefinition="TEXT") private String reason;
 @Column(name="created_at",insertable=false,updatable=false) private LocalDateTime createdAt;
 public void setMessageId(Long v){messageId=v;} public void setModeratorId(Long v){moderatorId=v;} public void setAction(String v){action=v;}
 public void setReason(String v){reason=v;}
}
