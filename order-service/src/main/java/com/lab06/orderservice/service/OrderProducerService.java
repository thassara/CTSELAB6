package com.lab06.orderservice.service;

import com.lab06.orderservice.dto.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Publishes OrderCreated events to the Kafka "order-topic".
 * All inter-service communication happens exclusively through this event;
 * no direct REST calls are made to other microservices.
 */
@Service
public class OrderProducerService {

    private static final Logger logger = LoggerFactory.getLogger(OrderProducerService.class);
    private static final String ORDER_TOPIC = "order-topic";

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public OrderProducerService(KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishOrderEvent(OrderEvent orderEvent) {
        logger.info("Publishing OrderCreated event for Order: {} to topic: {}",
                    orderEvent.getOrderId(), ORDER_TOPIC);

        kafkaTemplate.send(ORDER_TOPIC, orderEvent.getOrderId(), orderEvent)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        logger.info("OrderCreated event published successfully | " +
                                    "Order: {} | Partition: {} | Offset: {}",
                                    orderEvent.getOrderId(),
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                    } else {
                        logger.error("Failed to publish OrderCreated event for Order: {}",
                                     orderEvent.getOrderId(), ex);
                    }
                });
    }
}
