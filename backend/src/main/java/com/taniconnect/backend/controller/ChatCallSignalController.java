package com.taniconnect.backend.controller;

import com.taniconnect.backend.dto.CallSignalRequest;
import com.taniconnect.backend.entity.CallSession;
import com.taniconnect.backend.entity.User;
import com.taniconnect.backend.repository.CallSessionRepository;
import com.taniconnect.backend.repository.ConversationParticipantRepository;
import com.taniconnect.backend.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.Map;

@Controller
public class ChatCallSignalController {
    private final CallSessionRepository calls;
    private final ConversationParticipantRepository participants;
    private final UserRepository users;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatCallSignalController(
            CallSessionRepository calls,
            ConversationParticipantRepository participants,
            UserRepository users,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.calls = calls;
        this.participants = participants;
        this.users = users;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat/calls/{callId}/signal")
    public void relaySignal(
            @DestinationVariable Long callId,
            @Valid @Payload CallSignalRequest request,
            Principal principal
    ) {
        User sender = users.findByUsername(principal.getName())
                .orElseThrow(() -> new AccessDeniedException("User tidak ditemukan"));
        CallSession call = calls.findById(callId)
                .orElseThrow(() -> new IllegalArgumentException("Panggilan tidak ditemukan"));

        if (!participants.existsByConversationIdAndUserId(call.getConversationId(), sender.getId())
                || !participants.existsByConversationIdAndUserId(call.getConversationId(), request.targetUserId())) {
            throw new AccessDeniedException("Pengirim dan penerima harus menjadi peserta percakapan");
        }
        if (sender.getId().equals(request.targetUserId())) {
            throw new IllegalArgumentException("Sinyal tidak dapat dikirim ke diri sendiri");
        }
        if (!"RINGING".equals(call.getStatus()) && !"ONGOING".equals(call.getStatus())) {
            throw new IllegalArgumentException("Panggilan sudah tidak aktif");
        }
        if (("OFFER".equals(request.type()) || "ANSWER".equals(request.type()))
                && (request.sdp() == null || request.sdp().isBlank())) {
            throw new IllegalArgumentException("SDP wajib diisi untuk OFFER atau ANSWER");
        }
        if ("ICE_CANDIDATE".equals(request.type())
                && (request.candidate() == null || request.candidate().isBlank())) {
            throw new IllegalArgumentException("ICE candidate wajib diisi");
        }

        User target = users.findById(request.targetUserId())
                .orElseThrow(() -> new IllegalArgumentException("Penerima sinyal tidak ditemukan"));
        messagingTemplate.convertAndSendToUser(
                target.getUsername(),
                "/queue/call-signals",
                Map.of(
                        "event", "CALL_SIGNAL",
                        "callId", callId,
                        "fromUserId", sender.getId(),
                        "signal", request
                )
        );
    }
}
