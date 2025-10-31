package com.pumpfiction.chatbot.repository;

import com.pumpfiction.chatbot.entity.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatSessionRepository extends JpaRepository<ChatSession, String> {
    List<ChatSession> findByUserIdOrderByLastActiveDesc(String userId);
    Optional<ChatSession> findByIdAndUserId(String id, String userId);
}
