package com.pump_fiction.kafka_test.service;

import com.pump_fiction.kafka_test.model.TestMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@Slf4j
public class KafkaConsumerService {

    private final List<TestMessage> receivedMessages = new CopyOnWriteArrayList<>();

    @KafkaListener(topics = "test-topic", groupId = "kafka-test-group")
    public void consumeTestMessage(TestMessage message) {
        log.info("📩 [KAFKA-TEST] Received message: {}", message.getContent());
        receivedMessages.add(message);
    }

    public List<TestMessage> getReceivedMessages() {
        return new ArrayList<>(receivedMessages);
    }

    public void clearMessages() {
        receivedMessages.clear();
        log.info("🗑️ [KAFKA-TEST] Cleared all received messages");
    }
}
