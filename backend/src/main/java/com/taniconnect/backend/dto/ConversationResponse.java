package com.taniconnect.backend.dto;
import java.time.LocalDateTime;
import java.util.List;
public record ConversationResponse(Long id,String type,List<Long> participantIds,LocalDateTime createdAt) {}
