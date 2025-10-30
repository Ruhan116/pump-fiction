package com.pump_fiction.user_service.controller;

import com.pump_fiction.user_service.dto.GoalsRequest;
import com.pump_fiction.user_service.dto.GoalsResponse;
import com.pump_fiction.user_service.dto.UserProfileResponse;
import com.pump_fiction.user_service.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@Tag(name = "User Management", description = "User profile and goals management")
@Slf4j
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @Operation(summary = "Create user profile")
    public ResponseEntity<UserProfileResponse> createUserProfile(@RequestBody Map<String, Object> request) {
        UUID userId = UUID.fromString((String) request.get("userId"));
        String email = (String) request.get("email");
        String name = (String) request.get("name");
        String gender = (String) request.get("gender");
        Integer age = (Integer) request.get("age");
        Double weight = request.get("weight") != null ? ((Number) request.get("weight")).doubleValue() : null;
        Double height = request.get("height") != null ? ((Number) request.get("height")).doubleValue() : null;
        
        log.info("Creating profile for userId: {}", userId);
        UserProfileResponse response = userService.createUserProfile(userId, email, name, gender, age, weight, height);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get user profile")
    public ResponseEntity<UserProfileResponse> getUserProfile(@PathVariable UUID userId) {
        log.info("Getting profile for userId: {}", userId);
        UserProfileResponse response = userService.getUserProfile(userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{userId}/goals")
    @Operation(summary = "Get user goals")
    public ResponseEntity<GoalsResponse> getGoals(@PathVariable UUID userId) {
        log.info("Getting goals for userId: {}", userId);
        GoalsResponse response = userService.getGoals(userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{userId}/goals")
    @Operation(summary = "Create or update user goals")
    public ResponseEntity<GoalsResponse> upsertGoals(
            @PathVariable UUID userId,
            @RequestBody GoalsRequest request) {
        log.info("Upserting goals for userId: {}", userId);
        GoalsResponse response = userService.upsertGoals(userId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    @Operation(summary = "Health check endpoint")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "user-service");
        return ResponseEntity.ok(response);
    }
}
