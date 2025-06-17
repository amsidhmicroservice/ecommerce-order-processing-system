package com.amsidh.mvc.paymentservice.entity;

import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.time.Instant;
import java.util.Map;

public class PaymentEntity {
    private final String paymentId;
    private final String orderId;
    private final String status;
    private final Instant processedAt;

    public PaymentEntity(String paymentId, String orderId, String status, Instant processedAt) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.status = status;
        this.processedAt = processedAt;
    }

    public Map<String, AttributeValue> toAttributeMap() {
        return Map.of(
                "paymentId", AttributeValue.builder().s(paymentId).build(),
                "orderId", AttributeValue.builder().s(orderId).build(),
                "status", AttributeValue.builder().s(status).build(),
                "processedAt", AttributeValue.builder().s(processedAt.toString()).build()
        );
    }

    // Getters
    public String getPaymentId() { return paymentId; }
    public String getOrderId() { return orderId; }
    public String getStatus() { return status; }
    public Instant getProcessedAt() { return processedAt; }
}