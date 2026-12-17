package com.taniconnect.backend.controller;

import com.taniconnect.backend.dto.*;
import com.taniconnect.backend.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatService chatService;
    public ChatController(ChatService chatService){this.chatService=chatService;}

    @PostMapping("/conversations/direct")
    public ResponseEntity<ConversationResponse> createDirect(Authentication auth,@Valid @RequestBody DirectConversationRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(chatService.createDirect(auth.getName(),request.recipientId()));
    }
    @GetMapping("/conversations")
    public List<ConversationResponse> myConversations(Authentication auth){return chatService.myConversations(auth.getName());}
    @GetMapping("/conversations/{conversationId}/messages")
    public List<MessageResponse> messages(Authentication auth,@PathVariable Long conversationId){
        return chatService.getMessages(auth.getName(),conversationId);
    }
    @PostMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<MessageResponse> send(Authentication auth,@PathVariable Long conversationId,@Valid @RequestBody SendMessageRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(chatService.sendMessage(auth.getName(),conversationId,request.content()));
    }
    @DeleteMapping("/messages/{messageId}")
    public ResponseEntity<Void> deleteMessage(Authentication auth,@PathVariable Long messageId){
        chatService.deleteMessage(auth.getName(),messageId); return ResponseEntity.noContent().build();
    }
    @PostMapping("/messages/{messageId}/attachments")
    public ResponseEntity<AttachmentResponse> addAttachment(Authentication auth,@PathVariable Long messageId,@Valid @RequestBody AttachmentCreateRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(chatService.addAttachment(auth.getName(),messageId,request));
    }
    @GetMapping("/messages/{messageId}/attachments")
    public List<AttachmentResponse> attachments(Authentication auth,@PathVariable Long messageId){
        return chatService.getAttachments(auth.getName(),messageId);
    }
    @PostMapping("/conversations/{conversationId}/calls")
    public ResponseEntity<CallSessionResponse> startCall(Authentication auth,@PathVariable Long conversationId,@Valid @RequestBody CallCreateRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(chatService.startCall(auth.getName(),conversationId,request.callType()));
    }
    @PatchMapping("/calls/{callId}/status")
    public CallSessionResponse updateCall(Authentication auth,@PathVariable Long callId,@Valid @RequestBody CallStatusRequest request){
        return chatService.updateCall(auth.getName(),callId,request.status());
    }
    @GetMapping("/conversations/{conversationId}/calls")
    public List<CallSessionResponse> callHistory(Authentication auth,@PathVariable Long conversationId){
        return chatService.callHistory(auth.getName(),conversationId);
    }

    @PostMapping("/conversations/group")
    public ResponseEntity<ConversationResponse> createGroup(Authentication auth,@Valid @RequestBody GroupConversationRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(chatService.createGroup(auth.getName(),request.participantIds()));
    }
    @PatchMapping("/messages/{messageId}")
    public MessageResponse editMessage(Authentication auth,@PathVariable Long messageId,@Valid @RequestBody EditMessageRequest request){
        return chatService.editMessage(auth.getName(),messageId,request.content());
    }
    @PostMapping("/admin/messages/{messageId}/moderation")
    public ResponseEntity<Void> moderateMessage(Authentication auth,@PathVariable Long messageId,@Valid @RequestBody ModerateMessageRequest request){
        chatService.moderateMessage(auth.getName(),messageId,request.action(),request.reason());
        return ResponseEntity.noContent().build();
    }
}
