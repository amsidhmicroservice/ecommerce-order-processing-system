package com.amsidh.mvc.orderservice.dto;

import java.time.Instant;

public final class OrderResponseDTO {
    private final String orderId;
    private final String status;
    private final Instant timestamp;

    public OrderResponseDTO(String orderId, String status, Instant timestamp) {
        this.orderId = orderId;
        this.status = status;
        this.timestamp = timestamp;
    }

    // Getters
    public String getOrderId() { return orderId; }
    public String getStatus() { return status; }
    public Instant getTimestamp() { return timestamp; }
}