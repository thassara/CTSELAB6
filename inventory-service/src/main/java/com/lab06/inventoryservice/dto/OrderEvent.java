package com.lab06.inventoryservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Mirror of the Order Service OrderEvent DTO.
 * Each microservice owns its own copy of the event contract –
 * no shared library is required.
 */
public class OrderEvent {

    @JsonProperty("orderId")
    private String orderId;

    @JsonProperty("item")
    private String item;

    @JsonProperty("quantity")
    private int quantity;

    // ---- Constructors ----

    public OrderEvent() {}

    public OrderEvent(String orderId, String item, int quantity) {
        this.orderId = orderId;
        this.item = item;
        this.quantity = quantity;
    }

    // ---- Getters & Setters ----

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getItem() { return item; }
    public void setItem(String item) { this.item = item; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    @Override
    public String toString() {
        return "OrderEvent{orderId='" + orderId + "', item='" + item + "', quantity=" + quantity + "}";
    }
}
