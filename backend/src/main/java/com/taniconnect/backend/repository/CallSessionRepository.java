package com.taniconnect.backend.repository;

import com.taniconnect.backend.entity.CallSession;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CallSessionRepository extends JpaRepository<CallSession, Long> {
    List<CallSession> findByConversationIdOrderByCreatedAtDesc(Long conversationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CallSession c where c.id = :id")
    Optional<CallSession> findByIdForUpdate(@Param("id") Long id);
}
