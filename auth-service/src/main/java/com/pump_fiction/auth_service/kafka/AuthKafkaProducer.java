package com.pump_fiction.auth_service.kafka;

import com.pump_fiction.auth_service.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@Slf4j
public class AuthKafkaProducer {

    private static final String USER_REGISTERED_TOPIC = "user.registered";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public AuthKafkaProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishUserRegistered(User user) {
        UserRegisteredEvent event = UserRegisteredEvent.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .occurredAt(Instant.now())
                .build();

        kafkaTemplate.send(USER_REGISTERED_TOPIC, user.getId().toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("✅ [AUTH-SERVICE] Published user.registered event for userId: {}", user.getId());
                    } else {
                        log.error("❌ [AUTH-SERVICE] Failed to publish user.registered event", ex);
                    }
                });
    }
}
