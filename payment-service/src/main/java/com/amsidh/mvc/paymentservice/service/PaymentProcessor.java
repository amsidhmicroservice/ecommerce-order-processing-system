package com.amsidh.mvc.paymentservice.service;

import com.amsidh.mvc.paymentservice.entity.PaymentEntity;
import com.amsidh.mvc.paymentservice.exception.PaymentProcessingException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.eventbridge.EventBridgeClient;
import software.amazon.awssdk.services.eventbridge.model.PutEventsRequest;
import software.amazon.awssdk.services.eventbridge.model.PutEventsRequestEntry;

import java.time.Instant;
import java.util.UUID;

public class PaymentProcessor {
    private final DynamoDbClient dynamoDb;
    private final EventBridgeClient eventBridge;
    private final PaymentPublisher paymentPublisher;
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private final String paymentsTable;
    private final String eventBusName;

    private static final Logger log = LoggerFactory.getLogger(PaymentProcessor.class);


    public PaymentProcessor(DynamoDbClient dynamoDb,
                            EventBridgeClient eventBridge,
                            PaymentPublisher paymentPublisher,
                            String paymentsTable,
                            String eventBusName) {
        log.info("Initializing PaymentProcessor");
        this.dynamoDb = dynamoDb;
        this.eventBridge = eventBridge;
        this.paymentPublisher = paymentPublisher;
        this.paymentsTable = paymentsTable;
        this.eventBusName = eventBusName;
    }

    public void processPayment(String orderId) {
        log.info("Processing payment for order: {}", orderId);
        try {
            // 1. Process payment
            log.info("Processing payment for order: {}", orderId);
            boolean paymentSuccess = mockProcessPayment(orderId);

            log.info("Payment processed for order: {}", orderId);
            // 2. Save payment record
            PaymentEntity payment = savePaymentRecord(orderId, paymentSuccess);

            log.info("Payment record saved for order: {}", orderId);
            // 3. Publish event
            publishPaymentEvent(payment);

            log.info("Payment event published for order: {}", orderId);
            // 4. Notify next service (e.g., for refund handling)
            if (!paymentSuccess) {
                log.info("Publishing payment notification for order: {}", orderId);
                final String notification = paymentPublisher.publishPaymentNotification(orderId);
                log.info("Payment notification published for order: {} and notification {}", orderId, notification);
            }

        } catch (Exception e) {
            log.error("Error processing payment for order: {} and message is {}", orderId, e.getMessage(), e);
            throw new PaymentProcessingException("Payment processing failed", e);
        }
    }

    private boolean mockProcessPayment(String orderId) {
        // In production, integrate with Stripe/PayPal API
        return Math.random() > 0.1; // 90% success rate for demo
    }

    private PaymentEntity savePaymentRecord(String orderId, boolean success) {
        PaymentEntity payment = new PaymentEntity(
                UUID.randomUUID().toString(),
                orderId,
                success ? "SUCCESS" : "FAILED",
                Instant.now()
        );

        dynamoDb.putItem(PutItemRequest.builder()
                .tableName(paymentsTable)
                .item(payment.toAttributeMap())
                .build());

        return payment;
    }

    private void publishPaymentEvent(PaymentEntity payment) {
        try {
            final String eventDetail = OBJECT_MAPPER.writeValueAsString(payment);
            System.out.println("Publishing event: " + eventDetail);
            eventBridge.putEvents(PutEventsRequest.builder()
                    .entries(PutEventsRequestEntry.builder()
                            .source("payment.service")
                            .detailType("PaymentProcessed")
                            .detail(eventDetail)
                            .eventBusName(eventBusName)
                            .build())
                    .build());
        } catch (JsonProcessingException e) {
            System.err.println("Error publishing event: " + e.getMessage());
            throw new RuntimeException(e);
        }

    }
}