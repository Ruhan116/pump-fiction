package com.pump_fiction.workout_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutResponse {
    private UUID id;
    private LocalDate date;
    private String exercise;
    private Integer sets;
    private Integer reps;
    private Double weight;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
