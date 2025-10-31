package com.pumpfiction.chatbot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageResponse {
    private String messageId;
    private String role;
    private String content;
    private Integer tokensUsed;
    private LocalDateTime createdAt;
}
