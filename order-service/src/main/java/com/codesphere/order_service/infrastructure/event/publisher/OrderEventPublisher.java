package com.codesphere.order_service.infrastructure.event.publisher;

import com.codesphere.event.common.DomainEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * Publishes order-related domain events to Kafka.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Publishes an event to the specified topic.
     */
    public CompletableFuture<SendResult<String, Object>> publish(String topic, DomainEvent event) {
        String key = event.eventId();
        log.info("Publishing event [{}] with key [{}] to topic [{}]", event.getClass().getSimpleName(), key, topic);

        return kafkaTemplate.send(topic, key, event)
            .whenComplete((result, ex) -> {
                if (ex == null) {
                    log.debug("Successfully published event [{}] to topic [{}] at offset [{}]",
                        event.getClass().getSimpleName(), topic, result.getRecordMetadata().offset());
                } else {
                    log.error("Failed to publish event [{}] to topic [{}]", event.getClass().getSimpleName(), topic, ex);
                }
            });
    }
}