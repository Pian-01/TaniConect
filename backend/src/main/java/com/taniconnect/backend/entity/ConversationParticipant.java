package com.taniconnect.backend.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="conversation_participants",uniqueConstraints=@UniqueConstraint(columnNames={"conversation_id","user_id"}))
public class ConversationParticipant {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="conversation_id",nullable=false) private Long conversationId;
 @Column(name="user_id",nullable=false) private Long userId;
 @Column(name="joined_at",insertable=false,updatable=false) private LocalDateTime joinedAt;
 public Long getId(){return id;} public Long getConversationId(){return conversationId;} public Long getUserId(){return userId;}
 public void setConversationId(Long v){conversationId=v;} public void setUserId(Long v){userId=v;}
}
