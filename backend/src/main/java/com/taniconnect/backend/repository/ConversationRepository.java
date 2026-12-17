package com.taniconnect.backend.repository;
import com.taniconnect.backend.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ConversationRepository extends JpaRepository<Conversation,Long> {}
