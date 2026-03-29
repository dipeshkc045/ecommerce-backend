package com.codesphere.product.infrastructure.event.producer;

import com.codesphere.product.infrastructure.event.dto.ProductCreatedEvent;
import com.codesphere.product.infrastructure.event.dto.StockUpdatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendProductCreatedEvent(ProductCreatedEvent event) {
        log.info("Sending ProductCreatedEvent: {}", event);
        kafkaTemplate.send("product-created", event.getSku(), event);
    }

    public void sendStockUpdatedEvent(StockUpdatedEvent event) {
        log.info("Sending StockUpdatedEvent: {}", event);
        kafkaTemplate.send("stock-updated", event.getProductId().toString(), event);
    }
}
