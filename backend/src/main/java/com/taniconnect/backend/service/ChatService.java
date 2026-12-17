package com.taniconnect.backend.service;

import com.taniconnect.backend.dto.*;
import com.taniconnect.backend.entity.*;
import com.taniconnect.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class ChatService {
    private static final Pattern CONTACT_PATTERN = Pattern.compile(
            "(?i)(wa\\s?me|whatsapp|telegram|@[a-z0-9_]{4,}|\\+?\\d[\\d .()-]{8,}\\d)"
    );
    private final ConversationRepository conversations;
    private final ConversationParticipantRepository participants;
    private final MessageRepository messages;
    private final MessageAttachmentRepository attachments;
    private final MessageModerationLogRepository moderationLogs;
    private final CallSessionRepository calls;
    private final UserRepository users;
    private final NotificationService notifications;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatService(ConversationRepository conversations,
            ConversationParticipantRepository participants, MessageRepository messages,
            MessageAttachmentRepository attachments, MessageModerationLogRepository moderationLogs,
            CallSessionRepository calls, UserRepository users, NotificationService notifications,
            SimpMessagingTemplate messagingTemplate) {
        this.conversations=conversations; this.participants=participants; this.messages=messages;
        this.attachments=attachments; this.moderationLogs=moderationLogs; this.calls=calls;
        this.users=users; this.notifications=notifications; this.messagingTemplate=messagingTemplate;
    }

    @Transactional
    public ConversationResponse createDirect(String username, Long recipientId) {
        User sender=user(username);
        User recipient=users.findById(recipientId).orElseThrow(()->new IllegalArgumentException("Penerima tidak ditemukan"));
        if(sender.getId().equals(recipient.getId())) throw new IllegalArgumentException("Tidak dapat membuat chat dengan diri sendiri");
        List<ConversationParticipant> existing=participants.findByUserId(sender.getId());
        for(ConversationParticipant p:existing) {
            List<ConversationParticipant> members=participants.findByConversationId(p.getConversationId());
            if(members.size()==2 && members.stream().anyMatch(x->x.getUserId().equals(recipientId))) {
                Conversation c=conversations.findById(p.getConversationId()).orElse(null);
                if(c!=null && "PRIVATE".equals(c.getConversationType())) return conversationResponse(c);
            }
        }
        Conversation c=new Conversation(); c.setConversationType("PRIVATE"); c=conversations.save(c);
        addParticipant(c.getId(),sender.getId()); addParticipant(c.getId(),recipientId);
        notifications.createNotification(recipientId,"Pesan baru","Kamu menerima percakapan baru dari "+sender.getUsername()+".","NEW_CHAT",c.getId(),"CONVERSATION");
        return conversationResponse(c);
    }


    @Transactional
    public ConversationResponse createGroup(String username,List<Long> recipientIds) {
        User creator=user(username);
        if(recipientIds==null || recipientIds.size()<2 || recipientIds.size()>20)
            throw new IllegalArgumentException("Grup harus memiliki 2 sampai 20 anggota tambahan");
        Set<Long> ids=new LinkedHashSet<>(recipientIds);
        if(ids.size()!=recipientIds.size() || ids.contains(creator.getId()))
            throw new IllegalArgumentException("Daftar anggota grup duplikat atau berisi pembuat grup");
        for(Long id:ids) if(!users.existsById(id)) throw new IllegalArgumentException("User anggota grup tidak ditemukan: "+id);
        Conversation conversation=new Conversation(); conversation.setConversationType("GROUP");
        Conversation saved=conversations.save(conversation);
        addParticipant(saved.getId(),creator.getId());
        ids.forEach(id->addParticipant(saved.getId(),id));
        ids.forEach(id->notifications.createNotification(id,"Grup baru","Kamu ditambahkan ke percakapan grup.","NEW_CHAT",saved.getId(),"CONVERSATION"));
        return conversationResponse(saved);
    }

    @Transactional
    public MessageResponse editMessage(String username,Long messageId,String content) {
        User actor=user(username);
        Message message=messages.findById(messageId).orElseThrow(()->new IllegalArgumentException("Pesan tidak ditemukan"));
        requireParticipant(message.getConversationId(),actor.getId());
        if(!message.getSenderId().equals(actor.getId())) throw new IllegalArgumentException("Hanya pengirim yang dapat mengubah pesan");
        if(message.getDeletedAt()!=null) throw new IllegalArgumentException("Pesan yang dihapus tidak dapat diubah");
        if(content==null || content.isBlank() || content.length()>5000) throw new IllegalArgumentException("Pesan wajib diisi dan maksimal 5000 karakter");
        message.setContent(content.trim()); message.setUpdatedAt(LocalDateTime.now());
        Message saved=messages.save(message);
        publishAfterCommit("/topic/conversations/"+saved.getConversationId(),
                Map.of("event","MESSAGE_UPDATED","message",messageResponse(saved)));
        return messageResponse(saved);
    }

    @Transactional
    public void moderateMessage(String username,Long messageId,String action,String reason) {
        User moderator=user(username);
        boolean admin=moderator.getUserRoles().stream().anyMatch(r->"ADMIN".equalsIgnoreCase(r.getRole().getName()));
        if(!admin) throw new IllegalArgumentException("Hanya ADMIN yang dapat melakukan moderasi");
        Message message=messages.findById(messageId).orElseThrow(()->new IllegalArgumentException("Pesan tidak ditemukan"));
        if(!"HIDDEN".equals(action)&&!"RESTORED".equals(action)&&!"DELETED".equals(action))
            throw new IllegalArgumentException("Aksi moderasi tidak valid");
        if("HIDDEN".equals(action)||"DELETED".equals(action)) {
            message.setDeletedAt(LocalDateTime.now());
            if("DELETED".equals(action)) message.setContent(null);
        } else {
            message.setDeletedAt(null);
        }
        messages.save(message);
        MessageModerationLog log=new MessageModerationLog();
        log.setMessageId(messageId); log.setModeratorId(moderator.getId());
        log.setAction(action); log.setReason(reason);
        moderationLogs.save(log);
        publishAfterCommit("/topic/conversations/"+message.getConversationId(),
                Map.of("event","MESSAGE_MODERATED","messageId",message.getId(),"action",action));
    }

    @Transactional(readOnly=true)
    public List<ConversationResponse> myConversations(String username) {
        User u=user(username);
        return participants.findByUserId(u.getId()).stream()
                .map(p->conversations.findById(p.getConversationId()).orElse(null))
                .filter(Objects::nonNull).map(this::conversationResponse).toList();
    }

    @Transactional
    public MessageResponse sendMessage(String username,Long conversationId,String content) {
        User sender=user(username); requireParticipant(conversationId,sender.getId());
        if(content==null || content.isBlank() || content.length()>5000) throw new IllegalArgumentException("Pesan wajib diisi dan maksimal 5000 karakter");
        Message m=new Message(); m.setConversationId(conversationId); m.setSenderId(sender.getId());
        m.setContent(content.trim()); m.setMessageType("TEXT"); m.setUpdatedAt(LocalDateTime.now());
        Message saved=messages.save(m);
        publishAfterCommit("/topic/conversations/"+conversationId,
                Map.of("event","MESSAGE_CREATED","message",messageResponse(saved)));
        if(CONTACT_PATTERN.matcher(content).find()) {
            MessageModerationLog log=new MessageModerationLog(); log.setMessageId(saved.getId());
            log.setAction("FLAGGED"); log.setReason("Pesan terdeteksi mengandung informasi kontak eksternal");
            moderationLogs.save(log);
        }
        participants.findByConversationId(conversationId).stream()
                .filter(p->!p.getUserId().equals(sender.getId())).forEach(p->
                    notifications.createNotification(p.getUserId(),"Pesan baru","Kamu menerima pesan baru.","NEW_MESSAGE",conversationId,"CONVERSATION"));
        return messageResponse(saved);
    }

    @Transactional(readOnly=true)
    public List<MessageResponse> getMessages(String username,Long conversationId) {
        User u=user(username); requireParticipant(conversationId,u.getId());
        return messages.findByConversationIdAndDeletedAtIsNullOrderByCreatedAtAsc(conversationId)
                .stream().map(this::messageResponse).toList();
    }

    @Transactional
    public void deleteMessage(String username,Long messageId) {
        User u=user(username);
        Message m=messages.findById(messageId).orElseThrow(()->new IllegalArgumentException("Pesan tidak ditemukan"));
        requireParticipant(m.getConversationId(),u.getId());
        if(!m.getSenderId().equals(u.getId())) throw new IllegalArgumentException("Hanya pengirim yang dapat menghapus pesan");
        m.setDeletedAt(LocalDateTime.now()); m.setContent(null); messages.save(m);
        publishAfterCommit("/topic/conversations/"+m.getConversationId(),
                Map.of("event","MESSAGE_DELETED","messageId",m.getId(),"conversationId",m.getConversationId()));
        MessageModerationLog log=new MessageModerationLog();
        log.setMessageId(m.getId()); log.setAction("DELETED");
        log.setReason("Pesan dihapus oleh pengirim");
        moderationLogs.save(log);
    }

    @Transactional
    public AttachmentResponse addAttachment(String username,Long messageId,AttachmentCreateRequest input) {
        User u=user(username);
        Message m=messages.findById(messageId).orElseThrow(()->new IllegalArgumentException("Pesan tidak ditemukan"));
        requireParticipant(m.getConversationId(),u.getId());
        if(!m.getSenderId().equals(u.getId())) throw new IllegalArgumentException("Lampiran hanya dapat ditambahkan oleh pengirim");
        if(m.getDeletedAt()!=null) throw new IllegalArgumentException("Lampiran tidak dapat ditambahkan ke pesan yang dihapus");
        if(input.fileSize()!=null && input.fileSize()>25L*1024*1024)
            throw new IllegalArgumentException("Ukuran lampiran maksimal 25 MB");
        MessageAttachment a=new MessageAttachment(); a.setMessageId(messageId); a.setFileUrl(input.fileUrl());
        a.setFileName(input.fileName()); a.setFileType(input.fileType()); a.setFileSize(input.fileSize());
        String fileType=input.fileType()==null?"":input.fileType().toLowerCase();
        m.setMessageType(fileType.startsWith("image/")?"IMAGE":"FILE");
        m.setUpdatedAt(LocalDateTime.now());
        messages.save(m);
        MessageAttachment saved=attachments.save(a);
        publishAfterCommit("/topic/conversations/"+m.getConversationId(),
                Map.of("event","ATTACHMENT_ADDED","attachment",attachmentResponse(saved)));
        return attachmentResponse(saved);
    }

    @Transactional(readOnly=true)
    public List<AttachmentResponse> getAttachments(String username,Long messageId) {
        User u=user(username);
        Message m=messages.findById(messageId).orElseThrow(()->new IllegalArgumentException("Pesan tidak ditemukan"));
        requireParticipant(m.getConversationId(),u.getId());
        return attachments.findByMessageId(messageId).stream().map(this::attachmentResponse).toList();
    }

    @Transactional
    public CallSessionResponse startCall(String username,Long conversationId,String callType) {
        User initiator=user(username); requireParticipant(conversationId,initiator.getId());
        if(!"AUDIO".equals(callType)&&!"VIDEO".equals(callType)) throw new IllegalArgumentException("Jenis panggilan harus AUDIO atau VIDEO");
        CallSession call=new CallSession(); call.setConversationId(conversationId);
        call.setInitiatorId(initiator.getId()); call.setCallType(callType); call.setStatus("RINGING");
        CallSession saved=calls.save(call);
        publishAfterCommit("/topic/conversations/"+conversationId,
                Map.of("event","CALL_CREATED","call",callResponse(saved)));
        participants.findByConversationId(conversationId).stream().filter(p->!p.getUserId().equals(initiator.getId()))
                .forEach(p->notifications.createNotification(p.getUserId(),"Panggilan masuk",
                        "Panggilan "+callType.toLowerCase()+" masuk.","INCOMING_CALL",saved.getId(),"CALL"));
        return callResponse(saved);
    }

    @Transactional
    public CallSessionResponse updateCall(String username,Long callId,String status) {
        User actor=user(username);
        CallSession call=calls.findByIdForUpdate(callId).orElseThrow(()->new IllegalArgumentException("Panggilan tidak ditemukan"));
        requireParticipant(call.getConversationId(),actor.getId());
        String current=call.getStatus();
        boolean valid=("RINGING".equals(current)&&("ONGOING".equals(status)||"REJECTED".equals(status)||"CANCELLED".equals(status)))
                ||("ONGOING".equals(current)&&"COMPLETED".equals(status));
        if(!valid) throw new IllegalArgumentException("Transisi status panggilan tidak valid");
        if(("ONGOING".equals(status)||"REJECTED".equals(status)) && call.getInitiatorId().equals(actor.getId()))
            throw new IllegalArgumentException("Hanya penerima panggilan yang dapat menerima atau menolak");
        if("CANCELLED".equals(status)&&!call.getInitiatorId().equals(actor.getId()))
            throw new IllegalArgumentException("Hanya pemanggil yang dapat membatalkan panggilan");
        call.setStatus(status);
        if("ONGOING".equals(status)) call.setStartedAt(LocalDateTime.now());
        if("COMPLETED".equals(status)||"REJECTED".equals(status)||"CANCELLED".equals(status)) call.setEndedAt(LocalDateTime.now());
        CallSession saved=calls.save(call);
        publishAfterCommit("/topic/conversations/"+saved.getConversationId(),
                Map.of("event","CALL_STATUS_UPDATED","call",callResponse(saved)));
        return callResponse(saved);
    }

    @Transactional(readOnly=true)
    public List<CallSessionResponse> callHistory(String username,Long conversationId) {
        User u=user(username); requireParticipant(conversationId,u.getId());
        return calls.findByConversationIdOrderByCreatedAtDesc(conversationId).stream().map(this::callResponse).toList();
    }

    private void publishAfterCommit(String destination,Object payload) {
        Runnable publish=()->messagingTemplate.convertAndSend(destination,payload);
        if(TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit(){publish.run();}
            });
        } else {
            publish.run();
        }
    }

    private User user(String username){return users.findByUsername(username).orElseThrow(()->new IllegalArgumentException("User tidak ditemukan"));}
    private void requireParticipant(Long conversationId,Long userId){
        if(!conversations.existsById(conversationId)||!participants.existsByConversationIdAndUserId(conversationId,userId))
            throw new IllegalArgumentException("Kamu bukan peserta percakapan ini");
    }
    private void addParticipant(Long conversationId,Long userId){ConversationParticipant p=new ConversationParticipant();p.setConversationId(conversationId);p.setUserId(userId);participants.save(p);}
    private ConversationResponse conversationResponse(Conversation c){return new ConversationResponse(c.getId(),c.getConversationType(),participants.findByConversationId(c.getId()).stream().map(ConversationParticipant::getUserId).toList(),c.getCreatedAt());}
    private MessageResponse messageResponse(Message m){return new MessageResponse(m.getId(),m.getConversationId(),m.getSenderId(),m.getContent(),m.getMessageType(),m.getCreatedAt());}
    private AttachmentResponse attachmentResponse(MessageAttachment a){return new AttachmentResponse(a.getId(),a.getMessageId(),a.getFileUrl(),a.getFileName(),a.getFileType(),a.getFileSize(),a.getCreatedAt());}
    private CallSessionResponse callResponse(CallSession c){return new CallSessionResponse(c.getId(),c.getConversationId(),c.getInitiatorId(),c.getCallType(),c.getStatus(),c.getCreatedAt());}
}
