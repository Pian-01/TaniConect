package com.taniconnect.backend.dto;
import java.time.LocalDateTime;
public record CallSessionResponse(Long id,Long conversationId,Long initiatorId,String callType,String status,LocalDateTime createdAt) {}
