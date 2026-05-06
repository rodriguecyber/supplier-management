package com.brightcore.suppliermanagement.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
@RequiredArgsConstructor
public class SupplierKafkaProducer {

    private final KafkaTemplate<String, SupplierEvent> kafkaTemplate;

    @Value("${kafka.topic.supplier-events:supplier-events}")
    private String supplierEventsTopic;

    public void publishEvent(SupplierEvent event) {
        // Assign a unique event ID if not already set
        if (event.getEventId() == null || event.getEventId().isBlank()) {
            event.setEventId(UUID.randomUUID().toString());
        }

        CompletableFuture<SendResult<String, SupplierEvent>> future =
                kafkaTemplate.send(supplierEventsTopic, event.getEventId(), event);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish Kafka event [{}] for supplier [{}]: {}",
                        event.getEventType(), event.getSupplierId(), ex.getMessage());
            } else {
                log.info("Published Kafka event [{}] for supplier [{}] to topic [{}] partition [{}] offset [{}]",
                        event.getEventType(),
                        event.getSupplierId(),
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }
}
