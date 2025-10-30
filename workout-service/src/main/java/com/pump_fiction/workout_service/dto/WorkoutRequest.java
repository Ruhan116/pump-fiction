package com.pump_fiction.workout_service.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutRequest {
    
    @NotNull(message = "Date is required")
    @PastOrPresent(message = "Date cannot be in the future")
    private LocalDate date;
    
    @NotBlank(message = "Exercise name is required")
    @Size(max = 255, message = "Exercise name must not exceed 255 characters")
    private String exercise;
    
    @NotNull(message = "Sets is required")
    @Min(value = 1, message = "Sets must be at least 1")
    @Max(value = 100, message = "Sets must not exceed 100")
    private Integer sets;
    
    @NotNull(message = "Reps is required")
    @Min(value = 1, message = "Reps must be at least 1")
    @Max(value = 1000, message = "Reps must not exceed 1000")
    private Integer reps;
    
    @NotNull(message = "Weight is required")
    @Min(value = 0, message = "Weight must be at least 0 (for bodyweight exercises)")
    @Max(value = 9999, message = "Weight must not exceed 9999")
    private Double weight;
    
    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;
}
