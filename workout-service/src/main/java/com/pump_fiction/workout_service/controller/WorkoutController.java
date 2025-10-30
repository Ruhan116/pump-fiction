package com.pump_fiction.workout_service.controller;

import com.pump_fiction.workout_service.dto.*;
import com.pump_fiction.workout_service.service.WorkoutService;
import com.pump_fiction.workout_service.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/workouts")
@RequiredArgsConstructor
@Tag(name = "Workout Management", description = "APIs for workout logging and tracking")
public class WorkoutController {
    
    private final WorkoutService workoutService;
    private final SecurityUtils securityUtils;
    
    @GetMapping("/health")
    @Operation(summary = "Health check", security = @SecurityRequirement(name = ""))
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "workout-service");
        return ResponseEntity.ok(response);
    }
    
    @PostMapping
    @Operation(summary = "Create workout log", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<WorkoutResponse> createWorkout(@Valid @RequestBody WorkoutRequest request) {
        UUID userId = securityUtils.getCurrentUserId();
        WorkoutResponse response = workoutService.createWorkout(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping
    @Operation(summary = "Get workouts with filters", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<PagedResponse<WorkoutResponse>> getWorkouts(
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            @RequestParam(required = false) String exercise,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        UUID userId = securityUtils.getCurrentUserId();
        
        // Default date range: last 30 days
        LocalDate endDate = to != null ? to : LocalDate.now();
        LocalDate startDate = from != null ? from : endDate.minusDays(30);
        
        // Limit page size
        if (size > 100) {
            size = 100;
        }
        
        PagedResponse<WorkoutResponse> response = workoutService.getWorkouts(
            userId, startDate, endDate, exercise, page, size
        );
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get workout by ID", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<WorkoutResponse> getWorkout(@PathVariable UUID id) {
        UUID userId = securityUtils.getCurrentUserId();
        WorkoutResponse response = workoutService.getWorkout(userId, id);
        return ResponseEntity.ok(response);
    }
    
    @PatchMapping("/{id}")
    @Operation(summary = "Update workout", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<WorkoutResponse> updateWorkout(
            @PathVariable UUID id,
            @Valid @RequestBody WorkoutUpdateRequest request
    ) {
        UUID userId = securityUtils.getCurrentUserId();
        WorkoutResponse response = workoutService.updateWorkout(userId, id, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete workout", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<Void> deleteWorkout(@PathVariable UUID id) {
        UUID userId = securityUtils.getCurrentUserId();
        workoutService.deleteWorkout(userId, id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/summary/weekly")
    @Operation(summary = "Get weekly volume summary", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<WeeklySummaryResponse> getWeeklySummary(
            @RequestParam(required = false) Integer weeks,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to
    ) {
        UUID userId = securityUtils.getCurrentUserId();
        
        // Limit weeks to max 52
        if (weeks != null && weeks > 52) {
            weeks = 52;
        }
        
        WeeklySummaryResponse response = workoutService.getWeeklySummary(userId, weeks, from, to);
        return ResponseEntity.ok(response);
    }
}
