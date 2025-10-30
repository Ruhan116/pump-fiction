package com.pump_fiction.kafka_test.service;

import com.pump_fiction.kafka_test.model.TestMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@Slf4j
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaProducerService(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public TestMessage sendTestMessage(String topic, String content) {
        TestMessage message = TestMessage.builder()
                .id(UUID.randomUUID().toString())
                .content(content)
                .timestamp(Instant.now())
                .build();

        kafkaTemplate.send(topic, message.getId(), message)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("✅ [KAFKA-TEST] Sent message to topic '{}': {}", topic, content);
                    } else {
                        log.error("❌ [KAFKA-TEST] Failed to send message", ex);
                    }
                });

        return message;
    }
}
