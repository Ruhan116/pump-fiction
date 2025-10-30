package com.pump_fiction.kafka_test.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestMessage {
    private String id;
    private String content;
    private Instant timestamp;
}
