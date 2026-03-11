package com.lab06.billingservice.consumer;

import com.lab06.billingservice.dto.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer for the Billing Service.
 * Listens to the "order-topic" and reacts to every OrderCreated event
 * by simulating invoice generation.
 *
 * NOTE: Communication is exclusively event-driven; no REST calls are made.
 */
@Component
public class BillingConsumer {

    private static final Logger logger = LoggerFactory.getLogger(BillingConsumer.class);

    @KafkaListener(topics = "order-topic", groupId = "billing-group")
    public void consumeOrderEvent(OrderEvent orderEvent) {
        logger.info("==========================================================");
        logger.info("[BILLING SERVICE] OrderCreated Event Received");
        logger.info("==========================================================");
        logger.info("  Order ID  : {}", orderEvent.getOrderId());
        logger.info("  Item      : {}", orderEvent.getItem());
        logger.info("  Quantity  : {}", orderEvent.getQuantity());
        logger.info("----------------------------------------------------------");
        logger.info("  Action    : Generating invoice for Order {}",
                    orderEvent.getOrderId());
        // In a real system this would persist an invoice to the database
        String invoiceId = "INV-" + orderEvent.getOrderId();
        logger.info("  Result    : Invoice {} generated successfully", invoiceId);
        logger.info("==========================================================");
    }
}
