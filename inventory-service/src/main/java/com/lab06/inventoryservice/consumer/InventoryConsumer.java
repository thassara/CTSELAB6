package com.lab06.inventoryservice.consumer;

import com.lab06.inventoryservice.dto.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer for the Inventory Service.
 * Listens to the "order-topic" and reacts to every OrderCreated event
 * by simulating a stock-level update.
 *
 * NOTE: Communication is exclusively event-driven; no REST calls are made.
 */
@Component
public class InventoryConsumer {

    private static final Logger logger = LoggerFactory.getLogger(InventoryConsumer.class);

    @KafkaListener(topics = "order-topic", groupId = "inventory-group")
    public void consumeOrderEvent(OrderEvent orderEvent) {
        logger.info("==========================================================");
        logger.info("[INVENTORY SERVICE] OrderCreated Event Received");
        logger.info("==========================================================");
        logger.info("  Order ID  : {}", orderEvent.getOrderId());
        logger.info("  Item      : {}", orderEvent.getItem());
        logger.info("  Quantity  : {}", orderEvent.getQuantity());
        logger.info("----------------------------------------------------------");
        logger.info("  Action    : Updating stock for '{}' — reducing by {}",
                    orderEvent.getItem(), orderEvent.getQuantity());
        // In a real system this would call a repository / database update
        logger.info("  Result    : Stock updated successfully for Order {}",
                    orderEvent.getOrderId());
        logger.info("==========================================================");
    }
}
