package com.lab06.orderservice.controller;

import com.lab06.orderservice.dto.OrderEvent;
import com.lab06.orderservice.service.OrderProducerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST controller that exposes the Order Service API.
 * Accepts POST /orders requests and delegates event publishing to OrderProducerService.
 */
@RestController
@RequestMapping("/orders")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    private final OrderProducerService orderProducerService;

    public OrderController(OrderProducerService orderProducerService) {
        this.orderProducerService = orderProducerService;
    }

    /**
     * Create a new order.
     * Body: { "orderId": "ORD-1001", "item": "Laptop", "quantity": 1 }
     */
    @PostMapping
    public ResponseEntity<Map<String, String>> createOrder(@RequestBody OrderEvent orderEvent) {
        logger.info("Received order request: {}", orderEvent);

        orderProducerService.publishOrderEvent(orderEvent);

        Map<String, String> response = new LinkedHashMap<>();
        response.put("status", "Order created successfully");
        response.put("orderId", orderEvent.getOrderId());
        response.put("item", orderEvent.getItem());
        response.put("quantity", String.valueOf(orderEvent.getQuantity()));
        response.put("message", "OrderCreated event published to Kafka topic 'order-topic'");

        return ResponseEntity.ok(response);
    }

    /** Simple health/ping endpoint */
    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("Order Service is UP");
    }
}
