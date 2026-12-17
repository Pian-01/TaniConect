package com.taniconnect.backend.security;

import com.taniconnect.backend.entity.User;
import com.taniconnect.backend.repository.ConversationParticipantRepository;
import com.taniconnect.backend.repository.UserRepository;
import com.taniconnect.backend.service.JwtService;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class ChatWebSocketAuthInterceptor implements ChannelInterceptor {
    private static final Pattern CONVERSATION_TOPIC =
            Pattern.compile("^/topic/conversations/(\\d+)$");
    private static final Pattern CALL_SIGNAL_DESTINATION =
            Pattern.compile("^/app/chat/calls/(\\d+)/signal$");

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final UserRepository users;
    private final ConversationParticipantRepository participants;

    public ChatWebSocketAuthInterceptor(
            JwtService jwtService,
            UserDetailsService userDetailsService,
            UserRepository users,
            ConversationParticipantRepository participants
    ) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.users = users;
        this.participants = participants;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            authenticate(accessor);
        } else if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            authorizeSubscription(accessor);
        } else if (StompCommand.SEND.equals(accessor.getCommand())) {
            Principal principal = accessor.getUser();
            String destination = accessor.getDestination();
            if (principal == null || destination == null
                    || !CALL_SIGNAL_DESTINATION.matcher(destination).matches()) {
                throw new AccessDeniedException("Destination pengiriman WebSocket tidak diizinkan");
            }
        }
        return message;
    }

    private void authenticate(StompHeaderAccessor accessor) {
        String authorization = accessor.getFirstNativeHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new AccessDeniedException("Token JWT diperlukan untuk koneksi chat");
        }

        String token = authorization.substring(7);
        try {
            String username = jwtService.extractUsername(token);
            UserDetails details = userDetailsService.loadUserByUsername(username);
            if (!jwtService.isTokenValid(token, details.getUsername()) || !details.isEnabled()) {
                throw new AccessDeniedException("Token JWT tidak valid atau akun tidak aktif");
            }
            accessor.setUser(new UsernamePasswordAuthenticationToken(
                    details, null, details.getAuthorities()
            ));
        } catch (AccessDeniedException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new AccessDeniedException("Autentikasi WebSocket gagal");
        }
    }

    private void authorizeSubscription(StompHeaderAccessor accessor) {
        Principal principal = accessor.getUser();
        String destination = accessor.getDestination();
        if (principal == null || destination == null) {
            throw new AccessDeniedException("Subscription tidak terautentikasi");
        }

        if (destination.startsWith("/user/queue/")) {
            return;
        }

        Matcher matcher = CONVERSATION_TOPIC.matcher(destination);
        if (!matcher.matches()) {
            throw new AccessDeniedException("Destination chat tidak diizinkan");
        }

        Long conversationId = Long.valueOf(matcher.group(1));
        User user = users.findByUsername(principal.getName())
                .orElseThrow(() -> new AccessDeniedException("User tidak ditemukan"));
        if (!participants.existsByConversationIdAndUserId(conversationId, user.getId())) {
            throw new AccessDeniedException("Kamu bukan peserta percakapan ini");
        }
    }
}
