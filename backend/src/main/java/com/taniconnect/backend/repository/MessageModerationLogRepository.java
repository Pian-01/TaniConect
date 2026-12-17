package com.taniconnect.backend.repository;
import com.taniconnect.backend.entity.MessageModerationLog;
import org.springframework.data.jpa.repository.JpaRepository;
public interface MessageModerationLogRepository extends JpaRepository<MessageModerationLog,Long> {}
