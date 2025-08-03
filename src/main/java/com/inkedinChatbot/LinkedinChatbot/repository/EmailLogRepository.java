package com.inkedinChatbot.LinkedinChatbot.repository;

import com.inkedinChatbot.LinkedinChatbot.entity.EmailLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmailLogRepository extends JpaRepository<EmailLog, Long> {
    boolean existsByEmailIgnoreCase(String email);
}
