package com.pump_fiction.user_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileResponse {
    private UUID userId;
    private String email;
    private String name;
    private String gender;
    private Integer age;
    private Double weight;
    private Double height;
    private Instant createdAt;
    private Instant updatedAt;
}
