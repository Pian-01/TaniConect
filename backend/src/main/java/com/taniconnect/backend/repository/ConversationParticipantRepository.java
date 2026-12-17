package com.taniconnect.backend.repository;
import com.taniconnect.backend.entity.ConversationParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface ConversationParticipantRepository extends JpaRepository<ConversationParticipant,Long> {
 boolean existsByConversationIdAndUserId(Long conversationId,Long userId);
 Optional<ConversationParticipant> findByConversationIdAndUserId(Long conversationId,Long userId);
 List<ConversationParticipant> findByUserId(Long userId);
 List<ConversationParticipant> findByConversationId(Long conversationId);
}
