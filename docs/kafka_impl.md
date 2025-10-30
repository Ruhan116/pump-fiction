# Kafka Implementation Guide: Producer-Consumer Message Passing

## Overview

This document describes the complete implementation of Kafka-based asynchronous message passing between two independent Spring Boot microservices: a **Producer** service and a **Consumer** service.

---

## Architecture

```
┌─────────────────┐                    ┌─────────────────┐
│  Producer       │                    │   Consumer      │
│  Service        │                    │   Service       │
│  (Port 8082)    │                    │   (Port 8083)   │
└────────┬────────┘                    └────────▲────────┘
         │                                      │
         │ 1. Send Message                      │ 3. Consume Message
         │    kafkaTemplate.send()              │    @KafkaListener
         │                                      │
         └──────────►  Kafka Broker  ──────────┘
                       localhost:9092
                       Topic: test-topic
```

**Message Flow:**
1. Producer receives HTTP POST request
2. Producer sends message to Kafka topic via `KafkaTemplate`
3. Kafka broker stores message in topic partition
4. Consumer polls topic and receives message via `@KafkaListener`
5. Consumer processes message (logs to console)

---

## Project Structure

```
Test/
├── producer/
│   ├── pom.xml
│   ├── mvnw, mvnw.cmd, .mvn/
│   └── src/main/
│       ├── java/com/example/producer/
│       │   ├── ProducerApplication.java
│       │   ├── KafkaProducer.java
│       │   └── MessageController.java
│       └── resources/
│           └── application.properties
│
└── consumer/
    ├── pom.xml
    ├── mvnw, mvnw.cmd, .mvn/
    └── src/main/
        ├── java/com/example/consumer/
        │   ├── ConsumerApplication.java
        │   ├── KafkaConsumer.java
        │   └── HealthController.java
        └── resources/
            └── application.properties
```

---

## Implementation Details

### 1. Maven Dependencies (Both Services)

**File:** `pom.xml`

```xml
<dependencies>
    <!-- Spring Boot Web Starter -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Spring Kafka -->
    <dependency>
        <groupId>org.springframework.kafka</groupId>
        <artifactId>spring-kafka</artifactId>
    </dependency>

    <!-- Swagger/OpenAPI Documentation (Optional) -->
    <dependency>
        <groupId>org.springdoc</groupId>
        <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
        <version>2.1.0</version>
    </dependency>
</dependencies>
```

**Key Dependencies:**
- `spring-boot-starter-web`: REST API support
- `spring-kafka`: Kafka client integration
- `springdoc-openapi-starter-webmvc-ui`: Swagger UI (optional)

---

### 2. Producer Service Implementation

#### 2.1 Application Configuration

**File:** `producer/src/main/resources/application.properties`

```properties
spring.application.name=producer
server.port=8082

# Kafka Producer Configuration
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.StringSerializer
```

**Configuration Explained:**
- `server.port=8082`: Producer runs on port 8082
- `bootstrap-servers`: Kafka broker address (can be comma-separated list for clusters)
- `key-serializer`: Converts message keys to bytes (String format)
- `value-serializer`: Converts message values to bytes (String format)

#### 2.2 Main Application Class

**File:** `producer/src/main/java/com/example/producer/ProducerApplication.java`

```java
package com.example.producer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ProducerApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProducerApplication.class, args);
    }
}
```

**Notes:**
- `@SpringBootApplication`: Enables auto-configuration and component scanning
- No additional annotations needed for Kafka producer

#### 2.3 Kafka Producer Service

**File:** `producer/src/main/java/com/example/producer/KafkaProducer.java`

```java
package com.example.producer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendMessage(String topic, String message) {
        kafkaTemplate.send(topic, message);
        System.out.println("✅ [PRODUCER] Sent message: " + message);
    }
}
```

**Implementation Details:**
- `KafkaTemplate<String, String>`: Spring's abstraction for Kafka producer
  - First generic type: Key type (String)
  - Second generic type: Value type (String)
- `kafkaTemplate.send(topic, message)`: Sends message to specified topic
  - Returns `CompletableFuture<SendResult>` for async handling
  - Fire-and-forget pattern (no callback in this basic implementation)
- Constructor injection: Spring auto-configures KafkaTemplate bean

**Advanced Options (not implemented here):**
```java
// Send with key for partitioning
kafkaTemplate.send(topic, key, message);

// Send with callback for success/failure handling
kafkaTemplate.send(topic, message).whenComplete((result, ex) -> {
    if (ex == null) {
        System.out.println("Sent successfully: offset=" + result.getRecordMetadata().offset());
    } else {
        System.err.println("Failed to send: " + ex.getMessage());
    }
});
```

#### 2.4 REST Controller

**File:** `producer/src/main/java/com/example/producer/MessageController.java`

```java
package com.example.producer;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class MessageController {

    private final KafkaProducer producer;

    public MessageController(KafkaProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/send")
    public String sendMessage(@RequestParam String message) {
        producer.sendMessage("test-topic", message);
        return "Message sent: " + message;
    }
}
```

**Endpoint Details:**
- **Method:** POST
- **URL:** `/api/send?message=YourMessage`
- **Request Param:** `message` (String)
- **Response:** Confirmation string
- **Swagger:** Auto-documented at `/swagger-ui/index.html`

**Example Usage:**
```bash
curl -X POST "http://localhost:8082/api/send?message=Hello+Kafka"
# Response: "Message sent: Hello Kafka"
```

---

### 3. Consumer Service Implementation

#### 3.1 Application Configuration

**File:** `consumer/src/main/resources/application.properties`

```properties
spring.application.name=consumer
server.port=8083

# Kafka Consumer Configuration
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.consumer.group-id=consumer-service-group
spring.kafka.consumer.auto-offset-reset=earliest
spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.value-deserializer=org.apache.kafka.common.serialization.StringDeserializer
```

**Configuration Explained:**
- `server.port=8083`: Consumer runs on port 8083
- `group-id`: Consumer group identifier
  - Multiple consumers with same group-id share partitions (load balancing)
  - Different group-ids receive all messages independently
- `auto-offset-reset=earliest`: Start from beginning if no offset exists
  - `earliest`: Read from start of topic
  - `latest`: Only read new messages
  - `none`: Throw error if no offset found
- `key-deserializer`: Converts bytes to key object
- `value-deserializer`: Converts bytes to value object

#### 3.2 Main Application Class

**File:** `consumer/src/main/java/com/example/consumer/ConsumerApplication.java`

```java
package com.example.consumer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class ConsumerApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConsumerApplication.class, args);
    }
}
```

**Notes:**
- `@EnableKafka`: Enables detection of `@KafkaListener` annotations
  - Required for consumer functionality
  - Not needed for producer-only services

#### 3.3 Kafka Consumer Listener

**File:** `consumer/src/main/java/com/example/consumer/KafkaConsumer.java`

```java
package com.example.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumer {

    @KafkaListener(topics = "test-topic", groupId = "consumer-service-group")
    public void listen(String message) {
        System.out.println("📩 [CONSUMER] Received message: " + message);
    }
}
```

**Implementation Details:**
- `@KafkaListener`: Marks method as Kafka message listener
  - `topics`: Topic name(s) to subscribe to (can be array for multiple topics)
  - `groupId`: Consumer group ID (overrides application.properties if set)
- Method parameter: Message payload (auto-deserialized to String)
- Spring automatically:
  - Creates consumer instance
  - Subscribes to topic
  - Polls for messages
  - Deserializes messages
  - Invokes listener method
  - Commits offsets (by default)

**Advanced Listener Options:**
```java
@KafkaListener(
    topics = "test-topic",
    groupId = "consumer-service-group",
    containerFactory = "kafkaListenerContainerFactory",  // Custom config
    concurrency = "3"  // Parallel consumers
)
public void listen(
    @Payload String message,           // Message body
    @Header(KafkaHeaders.RECEIVED_KEY) String key,  // Message key
    @Header(KafkaHeaders.OFFSET) Long offset,       // Partition offset
    @Header(KafkaHeaders.RECEIVED_PARTITION) int partition  // Partition number
) {
    System.out.println("Message: " + message + ", Offset: " + offset);
}
```

#### 3.4 Health Check Endpoint (Optional)

**File:** `consumer/src/main/java/com/example/consumer/HealthController.java`

```java
package com.example.consumer;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public String health() {
        return "Consumer service is running!";
    }
}
```

**Purpose:**
- Verify consumer service is running
- Useful for health checks and monitoring
- **URL:** `GET http://localhost:8083/api/health`

---

## Running the Services

### Prerequisites
1. **Kafka Broker** running on `localhost:9092`
2. **Java 21** installed
3. **Maven** (wrapper included)

### Startup Sequence

#### 1. Start Kafka Broker
```bash
# Navigate to Kafka installation
cd C:\kafka

# Start Kafka (KRaft mode example)
.\bin\windows\kafka-server-start.bat .\config\kraft\server.properties
```

#### 2. Start Consumer Service (First)
```powershell
cd D:\Personal_Projects\PumpFiction\Test\consumer
.\mvnw.cmd spring-boot:run
```

**Wait for log message:**
```
Started ConsumerApplication in X.XXX seconds
[Consumer clientId=consumer-consumer-service-group-1, groupId=consumer-service-group] Successfully joined group
```

#### 3. Start Producer Service
```powershell
cd D:\Personal_Projects\PumpFiction\Test\producer
.\mvnw.cmd spring-boot:run
```

**Wait for log message:**
```
Started ProducerApplication in X.XXX seconds
Tomcat started on port 8082
```

#### 4. Send Test Message
```powershell
Invoke-RestMethod -Uri "http://localhost:8082/api/send?message=Hello+Kafka" -Method Post
```

**Expected Output:**

**Producer Console:**
```
✅ [PRODUCER] Sent message: Hello Kafka
```

**Consumer Console:**
```
📩 [CONSUMER] Received message: Hello Kafka
```

---

## Message Serialization Details

### String Serialization (Current Implementation)

**Producer:**
```properties
spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.StringSerializer
```

**Consumer:**
```properties
spring.kafka.consumer.value-deserializer=org.apache.kafka.common.serialization.StringDeserializer
```

**How it works:**
1. Producer converts String → UTF-8 bytes
2. Kafka stores bytes in topic partition
3. Consumer reads bytes and converts back to String

### JSON Serialization (For Complex Objects)

If you need to send JSON objects instead of simple strings:

**Add dependency:**
```xml
<dependency>
    <groupId>org.springframework.kafka</groupId>
    <artifactId>spring-kafka</artifactId>
</dependency>
```

**Producer configuration:**
```properties
spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JsonSerializer
```

**Consumer configuration:**
```properties
spring.kafka.consumer.value-deserializer=org.springframework.kafka.support.serializer.JsonDeserializer
spring.kafka.consumer.properties.spring.json.trusted.packages=*
```

**Producer code:**
```java
@Service
public class KafkaProducer {
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
    
    public void sendOrder(OrderEvent order) {
        kafkaTemplate.send("orders-topic", order);
    }
}
```

**Consumer code:**
```java
@Service
public class KafkaConsumer {
    @KafkaListener(topics = "orders-topic", groupId = "order-service")
    public void listen(OrderEvent order) {
        System.out.println("Received order: " + order.getOrderId());
    }
}
```

---

## Configuration Reference

### Common Producer Properties

```properties
# Basic Configuration
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.StringSerializer

# Performance Tuning
spring.kafka.producer.batch-size=16384                    # Batch size in bytes
spring.kafka.producer.buffer-memory=33554432              # Total memory buffer
spring.kafka.producer.compression-type=snappy             # Compression (none, gzip, snappy, lz4, zstd)
spring.kafka.producer.linger-ms=10                        # Delay before sending batch

# Reliability
spring.kafka.producer.acks=all                            # all/1/0 (strongest/medium/fastest)
spring.kafka.producer.retries=3                           # Retry attempts
spring.kafka.producer.enable-idempotence=true             # Exactly-once semantics

# Transactions (for exactly-once)
spring.kafka.producer.transaction-id-prefix=tx-           # Enable transactions
```

### Common Consumer Properties

```properties
# Basic Configuration
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.consumer.group-id=my-consumer-group
spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.value-deserializer=org.apache.kafka.common.serialization.StringDeserializer

# Offset Management
spring.kafka.consumer.auto-offset-reset=earliest          # earliest/latest/none
spring.kafka.consumer.enable-auto-commit=true             # Auto-commit offsets
spring.kafka.consumer.auto-commit-interval=5000           # Commit interval (ms)

# Performance Tuning
spring.kafka.consumer.fetch-min-size=1                    # Min bytes per fetch
spring.kafka.consumer.fetch-max-wait=500                  # Max wait time (ms)
spring.kafka.consumer.max-poll-records=500                # Max records per poll

# Session Management
spring.kafka.consumer.heartbeat-interval=3000             # Heartbeat interval (ms)
spring.kafka.consumer.session-timeout=30000               # Session timeout (ms)

# Concurrency
spring.kafka.listener.concurrency=3                       # Parallel consumers per listener
```

---

## Error Handling & Reliability

### Producer Error Handling

**Add callback for send confirmation:**
```java
public void sendMessage(String topic, String message) {
    kafkaTemplate.send(topic, message)
        .whenComplete((result, ex) -> {
            if (ex == null) {
                System.out.println("✅ Sent: offset=" + 
                    result.getRecordMetadata().offset());
            } else {
                System.err.println("❌ Failed: " + ex.getMessage());
                // Implement retry logic or alert
            }
        });
}
```

### Consumer Error Handling

**Default behavior:** Failed messages are retried, then skipped

**Custom error handler:**
```java
@Configuration
public class KafkaConfig {
    
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, String> 
            kafkaListenerContainerFactory(ConsumerFactory<String, String> consumerFactory) {
        
        ConcurrentKafkaListenerContainerFactory<String, String> factory = 
            new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        
        // Configure error handler
        factory.setCommonErrorHandler(new DefaultErrorHandler(
            new DeadLetterPublishingRecoverer(kafkaTemplate()),
            new FixedBackOff(1000L, 3)  // Retry 3 times with 1s delay
        ));
        
        return factory;
    }
}
```

### Dead Letter Topic (DLT)

**Configuration:**
```java
@Bean
public DeadLetterPublishingRecoverer recoverer(KafkaTemplate<String, String> template) {
    return new DeadLetterPublishingRecoverer(template,
        (record, ex) -> new TopicPartition(
            record.topic() + ".DLT",  // Send to topic-name.DLT
            record.partition()
        ));
}
```

---

## Testing Strategies

### 1. Manual Testing (Current Approach)

**Using curl:**
```bash
curl -X POST "http://localhost:8082/api/send?message=Test+Message"
```

**Using Swagger UI:**
1. Navigate to http://localhost:8082/swagger-ui/index.html
2. Expand `POST /api/send`
3. Click "Try it out"
4. Enter message and execute

### 2. Kafka Console Tools

**Produce messages directly:**
```bash
cd C:\kafka
.\bin\windows\kafka-console-producer.bat --topic test-topic --bootstrap-server localhost:9092
> Hello from console producer
```

**Consume messages directly:**
```bash
cd C:\kafka
.\bin\windows\kafka-console-consumer.bat --topic test-topic --bootstrap-server localhost:9092 --from-beginning
```

**List topics:**
```bash
.\bin\windows\kafka-topics.bat --list --bootstrap-server localhost:9092
```

**Describe topic:**
```bash
.\bin\windows\kafka-topics.bat --describe --topic test-topic --bootstrap-server localhost:9092
```

### 3. Integration Testing (Recommended for Production)

**Add test dependency:**
```xml
<dependency>
    <groupId>org.springframework.kafka</groupId>
    <artifactId>spring-kafka-test</artifactId>
    <scope>test</scope>
</dependency>
```

**Test example:**
```java
@SpringBootTest
@EmbeddedKafka(topics = "test-topic", partitions = 1)
class KafkaIntegrationTest {
    
    @Autowired
    private KafkaProducer producer;
    
    @Test
    void testMessageSendAndReceive() throws Exception {
        String message = "Integration Test Message";
        producer.sendMessage("test-topic", message);
        
        // Wait and verify consumer received it
        Thread.sleep(1000);
        // Add assertion logic
    }
}
```

---

## Security Considerations

### Basic Authentication (SASL/PLAIN)

**Producer/Consumer configuration:**
```properties
# Security Protocol
spring.kafka.properties.security.protocol=SASL_PLAINTEXT

# SASL Mechanism
spring.kafka.properties.sasl.mechanism=PLAIN

# JAAS Configuration
spring.kafka.properties.sasl.jaas.config=org.apache.kafka.common.security.plain.PlainLoginModule required \
  username="kafka-user" \
  password="kafka-password";
```

### SSL/TLS Encryption

```properties
spring.kafka.properties.security.protocol=SSL
spring.kafka.ssl.trust-store-location=classpath:kafka.client.truststore.jks
spring.kafka.ssl.trust-store-password=truststore-password
spring.kafka.ssl.key-store-location=classpath:kafka.client.keystore.jks
spring.kafka.ssl.key-store-password=keystore-password
```

---

## Performance Optimization

### Producer Optimization

1. **Batching:** Increase `batch-size` and `linger-ms`
2. **Compression:** Use `compression-type=snappy` or `lz4`
3. **Async Sending:** Don't wait for acknowledgment unless necessary
4. **Connection Pooling:** Reuse KafkaTemplate (Spring does this by default)

### Consumer Optimization

1. **Parallel Processing:** Increase `concurrency` in listener configuration
2. **Batch Consumption:** Process multiple records at once
3. **Partition Assignment:** More partitions = more parallelism
4. **Commit Strategy:** Manual commits for better control

**Batch listener example:**
```java
@KafkaListener(topics = "test-topic", groupId = "batch-consumer")
public void listenBatch(List<String> messages) {
    System.out.println("Received batch of " + messages.size() + " messages");
    // Process all messages in batch
}
```

---

## Monitoring & Observability

### Key Metrics to Monitor

**Producer:**
- Message send rate
- Send latency
- Error rate
- Batch size

**Consumer:**
- Message consumption rate
- Consumer lag (messages behind)
- Rebalance frequency
- Processing time

### Spring Boot Actuator Integration

**Add dependency:**
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

**Enable metrics:**
```properties
management.endpoints.web.exposure.include=health,metrics,prometheus
management.metrics.export.prometheus.enabled=true
```

**Access metrics:**
```bash
curl http://localhost:8082/actuator/metrics/kafka.producer.record-send-total
curl http://localhost:8083/actuator/metrics/kafka.consumer.records-consumed-total
```

---

## Troubleshooting Guide

### Issue: Consumer Not Receiving Messages

**Possible Causes:**
1. Different `bootstrap-servers` configuration
2. Topic doesn't exist and auto-creation is disabled
3. Consumer started with `auto-offset-reset=latest` (only reads new messages)
4. Firewall blocking Kafka port
5. Consumer not subscribed to correct topic

**Solutions:**
- Verify Kafka is running: `netstat -an | findstr 9092`
- Check topic exists: `kafka-topics.bat --list --bootstrap-server localhost:9092`
- Set `auto-offset-reset=earliest` to read from beginning
- Check consumer logs for errors

### Issue: Port Already in Use

**Error:** `Port 8082 is already in use`

**Solution:** Change port in `application.properties`:
```properties
server.port=8084  # Use different port
```

### Issue: Serialization Error

**Error:** `SerializationException: Can't convert value`

**Solution:** Ensure matching serializers/deserializers:
- Producer serializer must match consumer deserializer
- For JSON: Configure trusted packages in consumer

### Issue: Kafka Connection Timeout

**Error:** `Connection to node -1 could not be established`

**Solutions:**
1. Verify Kafka is running
2. Check `advertised.listeners` in Kafka config
3. Ensure no firewall blocking port 9092
4. Use correct hostname/IP in `bootstrap-servers`

---

## Production Deployment Checklist

- [ ] Use environment-specific configuration (dev/staging/prod)
- [ ] Configure proper consumer group IDs
- [ ] Enable message compression
- [ ] Set appropriate retention policies
- [ ] Implement error handling and DLT
- [ ] Configure monitoring and alerting
- [ ] Use Schema Registry for message contracts (Avro/Protobuf)
- [ ] Enable security (SASL/SSL)
- [ ] Set up log aggregation
- [ ] Configure resource limits (memory, CPU)
- [ ] Implement graceful shutdown
- [ ] Use connection pooling
- [ ] Configure backpressure handling
- [ ] Set up disaster recovery plan
- [ ] Document message schemas

---

## Summary

This implementation demonstrates:
- ✅ **Microservice Architecture:** Independent producer and consumer services
- ✅ **Asynchronous Communication:** Non-blocking message passing via Kafka
- ✅ **Loose Coupling:** Services communicate via topic contract, not direct calls
- ✅ **Scalability:** Can scale producer and consumer independently
- ✅ **Reliability:** Built-in retry, acknowledgment, and offset management
- ✅ **Observability:** Swagger UI for API testing, console logs for debugging

**Key Takeaways:**
1. Producer uses `KafkaTemplate` to send messages
2. Consumer uses `@KafkaListener` to receive messages
3. Both services connect to same Kafka broker
4. Messages are serialized/deserialized automatically
5. Spring Boot auto-configures most Kafka components

---

## References

- [Spring Kafka Documentation](https://spring.io/projects/spring-kafka)
- [Apache Kafka Documentation](https://kafka.apache.org/documentation/)
- [Spring Boot Kafka Properties](https://docs.spring.io/spring-boot/docs/current/reference/html/application-properties.html#appendix.application-properties.integration)
- [Kafka Producer Config](https://kafka.apache.org/documentation/#producerconfigs)
- [Kafka Consumer Config](https://kafka.apache.org/documentation/#consumerconfigs)
