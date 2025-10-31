package com.pumpfiction.chatbot.service;

import com.pumpfiction.chatbot.dto.MessageResponse;
import com.pumpfiction.chatbot.dto.SessionResponse;
import com.pumpfiction.chatbot.dto.TranscriptResponse;
import com.pumpfiction.chatbot.entity.ChatMessage;
import com.pumpfiction.chatbot.entity.ChatSession;
import com.pumpfiction.chatbot.repository.ChatMessageRepository;
import com.pumpfiction.chatbot.repository.ChatSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatbotService {

    private final ChatSessionRepository sessionRepository;
    private final ChatMessageRepository messageRepository;
    private final OpenAIService openAIService;

    @Transactional
    public SessionResponse createSession(String userId, String context) {
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setContext(context);
        
        session = sessionRepository.save(session);
        
        return new SessionResponse(
            session.getId(),
            session.getUserId(),
            session.getCreatedAt(),
            session.getLastActive()
        );
    }

    @Transactional
    public MessageResponse sendMessage(String sessionId, String userId, String messageContent) {
        // Verify session ownership
        ChatSession session = sessionRepository.findByIdAndUserId(sessionId, userId)
            .orElseThrow(() -> new RuntimeException("Session not found or access denied"));

        // Save user message
        ChatMessage userMessage = new ChatMessage();
        userMessage.setSessionId(sessionId);
        userMessage.setRole("user");
        userMessage.setContent(messageContent);
        messageRepository.save(userMessage);

        // Get conversation history (last 10 messages for context)
        List<ChatMessage> history = messageRepository.findTop10BySessionIdOrderByCreatedAtDesc(sessionId);
        Collections.reverse(history); // Oldest first

        // Generate AI response
        OpenAIService.AIResponse aiResponse = openAIService.generateResponse(history, messageContent);

        // Save assistant message
        ChatMessage assistantMessage = new ChatMessage();
        assistantMessage.setSessionId(sessionId);
        assistantMessage.setRole("assistant");
        assistantMessage.setContent(aiResponse.getContent());
        assistantMessage.setTokensUsed(aiResponse.getTokensUsed());
        assistantMessage = messageRepository.save(assistantMessage);

        // Update session last active
        session.setLastActive(LocalDateTime.now());
        sessionRepository.save(session);

        return new MessageResponse(
            assistantMessage.getId(),
            assistantMessage.getRole(),
            assistantMessage.getContent(),
            assistantMessage.getTokensUsed(),
            assistantMessage.getCreatedAt()
        );
    }

    public TranscriptResponse getSessionTranscript(String sessionId, String userId, int page, int size) {
        // Verify session ownership
        sessionRepository.findByIdAndUserId(sessionId, userId)
            .orElseThrow(() -> new RuntimeException("Session not found or access denied"));

        // Get messages with pagination
        PageRequest pageRequest = PageRequest.of(page, size);
        Page<ChatMessage> messagePage = messageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId, pageRequest);

        List<MessageResponse> messages = messagePage.getContent().stream()
            .map(msg -> new MessageResponse(
                msg.getId(),
                msg.getRole(),
                msg.getContent(),
                msg.getTokensUsed(),
                msg.getCreatedAt()
            ))
            .collect(Collectors.toList());

        return new TranscriptResponse(
            sessionId,
            messages,
            messagePage.getTotalElements(),
            page,
            size
        );
    }

    public List<SessionResponse> getUserSessions(String userId) {
        List<ChatSession> sessions = sessionRepository.findByUserIdOrderByLastActiveDesc(userId);
        
        return sessions.stream()
            .map(session -> new SessionResponse(
                session.getId(),
                session.getUserId(),
                session.getCreatedAt(),
                session.getLastActive()
            ))
            .collect(Collectors.toList());
    }
}
