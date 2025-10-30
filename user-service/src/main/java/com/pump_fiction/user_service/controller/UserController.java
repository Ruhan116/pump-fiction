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
