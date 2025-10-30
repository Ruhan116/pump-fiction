package com.pump_fiction.user_service.kafka;

import com.pump_fiction.user_service.model.UserProfile;
import com.pump_fiction.user_service.repository.UserProfileRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class UserKafkaConsumer {

    private final UserProfileRepository userProfileRepository;

    public UserKafkaConsumer(UserProfileRepository userProfileRepository) {
        this.userProfileRepository = userProfileRepository;
    }

    @KafkaListener(topics = "user.registered", groupId = "user-service-group", autoStartup = "${kafka.consumer.enabled:false}")
    @Transactional
    public void handleUserRegistered(UserRegisteredEvent event) {
        log.info("📩 [USER-SERVICE] Received user.registered event for userId: {}", event.getUserId());

        try {
            // Create user profile from registration event
            UserProfile profile = UserProfile.builder()
                    .userId(event.getUserId())
                    .email(event.getEmail())
                    .name(event.getName())
                    .build();

            userProfileRepository.save(profile);
            log.info("✅ [USER-SERVICE] Created user profile for userId: {}", event.getUserId());
        } catch (Exception e) {
            log.error("❌ [USER-SERVICE] Failed to process user.registered event", e);
            throw e; // Rethrow to trigger Kafka retry
        }
    }
}
