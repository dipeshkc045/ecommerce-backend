package com.codesphere.user_service.infrastructure.event.publisher;

import com.codesphere.user_service.infrastructure.event.common.DomainEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Base event publisher for publishing domain events to Kafka.
 * Uses modern CompletableFuture API for async operations.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DomainEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Publishes a domain event to the specified topic.
     * Uses the aggregate ID as the partition key for ordering guarantees.
     *
     * @param topic The Kafka topic to publish to
     * @param event The domain event to publish
     * @return CompletableFuture with the send result
     */
    public CompletableFuture<SendResult<String, Object>> publish(String topic, DomainEvent event) {
        Objects.requireNonNull(topic, "topic must not be null");
        Objects.requireNonNull(event, "event must not be null");

        log.info("Publishing event: type={}, aggregateId={}, correlationId={}, topic={}",
                event.eventType(), event.aggregateId(), event.correlationId(), topic);

        String key = Objects.requireNonNull(event.aggregateId(), "aggregateId must not be null");
        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topic, key, event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Event published successfully: type={}, partition={}, offset={}",
                        event.eventType(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                log.error("Failed to publish event: type={}, aggregateId={}, error={}",
                        event.eventType(), event.aggregateId(), ex.getMessage(), ex);
            }
        });

        return future;
    }

    /**
     * Publishes an event and waits for completion (blocking).
     * Use sparingly - prefer async publishing when possible.
     */
    public void publishAndWait(String topic, DomainEvent event) {
        try {
            publish(topic, event).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Event publishing interrupted: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to publish event - interrupted", e);
        } catch (java.util.concurrent.ExecutionException e) {
            log.error("Error publishing event synchronously: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to publish event", e);
        }
    }
}
