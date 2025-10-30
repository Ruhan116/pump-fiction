package com.pump_fiction.kafka_test.controller;

import com.pump_fiction.kafka_test.model.TestMessage;
import com.pump_fiction.kafka_test.service.KafkaConsumerService;
import com.pump_fiction.kafka_test.service.KafkaProducerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/kafka")
@Tag(name = "Kafka Test", description = "Test Kafka producer and consumer functionality")
@Slf4j
public class KafkaTestController {

    private final KafkaProducerService producerService;
    private final KafkaConsumerService consumerService;

    public KafkaTestController(KafkaProducerService producerService,
                              KafkaConsumerService consumerService) {
        this.producerService = producerService;
        this.consumerService = consumerService;
    }

    @PostMapping("/send")
    @Operation(summary = "Send a test message to Kafka topic")
    public ResponseEntity<TestMessage> sendMessage(
            @Parameter(description = "Kafka topic name", example = "test-topic")
            @RequestParam(defaultValue = "test-topic") String topic,
            @Parameter(description = "Message content", example = "Hello Kafka!")
            @RequestParam String message) {
        log.info("Sending message to topic '{}': {}", topic, message);
        TestMessage sent = producerService.sendTestMessage(topic, message);
        return ResponseEntity.ok(sent);
    }

    @GetMapping("/messages")
    @Operation(summary = "Get all received messages from Kafka")
    public ResponseEntity<List<TestMessage>> getReceivedMessages() {
        List<TestMessage> messages = consumerService.getReceivedMessages();
        log.info("Retrieving {} received messages", messages.size());
        return ResponseEntity.ok(messages);
    }

    @DeleteMapping("/messages")
    @Operation(summary = "Clear all received messages")
    public ResponseEntity<Map<String, String>> clearMessages() {
        consumerService.clearMessages();
        Map<String, String> response = new HashMap<>();
        response.put("status", "cleared");
        response.put("message", "All received messages have been cleared");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    @Operation(summary = "Health check endpoint")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "kafka-test");
        response.put("receivedMessageCount", consumerService.getReceivedMessages().size());
        return ResponseEntity.ok(response);
    }
}
