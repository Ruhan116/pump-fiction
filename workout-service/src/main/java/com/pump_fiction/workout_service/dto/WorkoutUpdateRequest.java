package com.pump_fiction.workout_service.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutUpdateRequest {
    
    @Size(max = 255, message = "Exercise name must not exceed 255 characters")
    private String exercise;
    
    @Min(value = 1, message = "Sets must be at least 1")
    @Max(value = 100, message = "Sets must not exceed 100")
    private Integer sets;
    
    @Min(value = 1, message = "Reps must be at least 1")
    @Max(value = 1000, message = "Reps must not exceed 1000")
    private Integer reps;
    
    @Min(value = 0, message = "Weight must be at least 0")
    @Max(value = 9999, message = "Weight must not exceed 9999")
    private Double weight;
    
    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;
}
