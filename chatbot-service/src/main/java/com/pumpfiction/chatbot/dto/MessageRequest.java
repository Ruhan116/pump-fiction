package com.pumpfiction.chatbot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageRequest {
    @NotBlank(message = "Role is required")
    @Pattern(regexp = "user", message = "Only 'user' role is allowed for sending messages")
    private String role;

    @NotBlank(message = "Content is required")
    @Size(max = 2000, message = "Message content must not exceed 2000 characters")
    private String content;
}
