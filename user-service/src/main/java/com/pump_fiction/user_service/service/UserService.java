package com.pump_fiction.user_service.service;

import com.pump_fiction.user_service.dto.GoalsRequest;
import com.pump_fiction.user_service.dto.GoalsResponse;
import com.pump_fiction.user_service.dto.UserProfileResponse;
import com.pump_fiction.user_service.model.Goals;
import com.pump_fiction.user_service.model.UserProfile;
import com.pump_fiction.user_service.repository.GoalsRepository;
import com.pump_fiction.user_service.repository.UserProfileRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
public class UserService {

    private final UserProfileRepository userProfileRepository;
    private final GoalsRepository goalsRepository;

    public UserService(UserProfileRepository userProfileRepository,
                      GoalsRepository goalsRepository) {
        this.userProfileRepository = userProfileRepository;
        this.goalsRepository = goalsRepository;
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getUserProfile(UUID userId) {
        UserProfile profile = userProfileRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User profile not found"));

        return mapToUserProfileResponse(profile);
    }

    @Transactional(readOnly = true)
    public GoalsResponse getGoals(UUID userId) {
        Goals goals = goalsRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Goals not found for user"));

        return mapToGoalsResponse(goals);
    }

    @Transactional
    public UserProfileResponse createUserProfile(UUID userId, String email, String name, 
                                                 String gender, Integer age, Double weight, Double height) {
        // Check if profile already exists
        if (userProfileRepository.existsById(userId)) {
            throw new IllegalArgumentException("User profile already exists");
        }

        UserProfile profile = UserProfile.builder()
                .userId(userId)
                .email(email)
                .name(name)
                .gender(gender)
                .age(age)
                .weight(weight)
                .height(height)
                .build();

        profile = userProfileRepository.save(profile);
        log.info("Created user profile for userId: {}", userId);

        return mapToUserProfileResponse(profile);
    }

    @Transactional
    public GoalsResponse upsertGoals(UUID userId, GoalsRequest request) {
        // Check if user exists
        if (!userProfileRepository.existsById(userId)) {
            throw new IllegalArgumentException("User profile not found");
        }

        // Find existing goals or create new
        Goals goals = goalsRepository.findByUserId(userId)
                .orElse(Goals.builder().userId(userId).build());

        // Update goals
        goals.setTargetWeight(request.getTargetWeight());
        goals.setTargetCalories(request.getTargetCalories());
        goals.setTargetProtein(request.getTargetProtein());
        goals.setTargetCarbs(request.getTargetCarbs());
        goals.setTargetFat(request.getTargetFat());

        goals = goalsRepository.save(goals);
        log.info("Upserted goals for userId: {}", userId);

        return mapToGoalsResponse(goals);
    }

    private UserProfileResponse mapToUserProfileResponse(UserProfile profile) {
        return UserProfileResponse.builder()
                .userId(profile.getUserId())
                .email(profile.getEmail())
                .name(profile.getName())
                .gender(profile.getGender())
                .age(profile.getAge())
                .weight(profile.getWeight())
                .height(profile.getHeight())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }

    private GoalsResponse mapToGoalsResponse(Goals goals) {
        return GoalsResponse.builder()
                .userId(goals.getUserId())
                .targetWeight(goals.getTargetWeight())
                .targetCalories(goals.getTargetCalories())
                .targetProtein(goals.getTargetProtein())
                .targetCarbs(goals.getTargetCarbs())
                .targetFat(goals.getTargetFat())
                .build();
    }
}
