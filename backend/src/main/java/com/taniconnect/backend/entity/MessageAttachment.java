package com.taniconnect.backend.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="message_attachments")
public class MessageAttachment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="message_id",nullable=false) private Long messageId;
 @Column(name="file_url",nullable=false,columnDefinition="TEXT") private String fileUrl;
 @Column(name="file_name") private String fileName;
 @Column(name="file_type") private String fileType;
 @Column(name="file_size") private Long fileSize;
 @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
 @PrePersist protected void onCreate(){if(createdAt==null)createdAt=LocalDateTime.now();}
 public Long getId(){return id;} public Long getMessageId(){return messageId;} public String getFileUrl(){return fileUrl;}
 public String getFileName(){return fileName;} public String getFileType(){return fileType;} public Long getFileSize(){return fileSize;} public LocalDateTime getCreatedAt(){return createdAt;}
 public void setMessageId(Long v){messageId=v;} public void setFileUrl(String v){fileUrl=v;}
 public void setFileName(String v){fileName=v;} public void setFileType(String v){fileType=v;} public void setFileSize(Long v){fileSize=v;}
}
