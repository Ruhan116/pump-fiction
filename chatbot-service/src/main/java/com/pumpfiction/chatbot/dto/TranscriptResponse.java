package com.pumpfiction.chatbot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TranscriptResponse {
    private String sessionId;
    private List<MessageResponse> messages;
    private long totalMessages;
    private int currentPage;
    private int pageSize;
}
