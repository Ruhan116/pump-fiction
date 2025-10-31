package com.pumpfiction.chatbot.controller;

import com.pumpfiction.chatbot.dto.MessageRequest;
import com.pumpfiction.chatbot.dto.MessageResponse;
import com.pumpfiction.chatbot.dto.SessionResponse;
import com.pumpfiction.chatbot.dto.TranscriptResponse;
import com.pumpfiction.chatbot.service.ChatbotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/chatbot")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class ChatbotController {

    private final ChatbotService chatbotService;

    /**
     * Create a new chat session
     * For prototype: No authentication required, userId passed in header
     */
    @PostMapping("/sessions")
    public ResponseEntity<SessionResponse> createSession(
            @RequestHeader(value = "X-User-Id", required = false, defaultValue = "test-user") String userId,
            @RequestBody(required = false) Map<String, Object> body) {
        
        String context = body != null && body.containsKey("context") 
            ? body.get("context").toString() 
            : null;
        
        SessionResponse response = chatbotService.createSession(userId, context);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Send a message to the chatbot
     */
    @PostMapping("/sessions/{sessionId}/messages")
    public ResponseEntity<MessageResponse> sendMessage(
            @PathVariable String sessionId,
            @RequestHeader(value = "X-User-Id", required = false, defaultValue = "test-user") String userId,
            @Valid @RequestBody MessageRequest request) {
        
        try {
            MessageResponse response = chatbotService.sendMessage(
                sessionId, 
                userId, 
                request.getContent()
            );
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Get session transcript
     */
    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<TranscriptResponse> getTranscript(
            @PathVariable String sessionId,
            @RequestHeader(value = "X-User-Id", required = false, defaultValue = "test-user") String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        try {
            // Limit max page size
            if (size > 100) size = 100;
            
            TranscriptResponse response = chatbotService.getSessionTranscript(
                sessionId, 
                userId, 
                page, 
                size
            );
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Get all sessions for a user
     */
    @GetMapping("/sessions")
    public ResponseEntity<List<SessionResponse>> getUserSessions(
            @RequestHeader(value = "X-User-Id", required = false, defaultValue = "test-user") String userId) {
        
        List<SessionResponse> sessions = chatbotService.getUserSessions(userId);
        return ResponseEntity.ok(sessions);
    }
}
