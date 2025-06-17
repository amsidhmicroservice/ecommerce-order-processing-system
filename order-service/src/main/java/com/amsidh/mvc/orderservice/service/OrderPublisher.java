package com.amsidh.mvc.orderservice.service;

import com.amsidh.mvc.orderservice.exception.PaymentPublishException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;
import software.amazon.lambda.powertools.tracing.Tracing;

import java.util.List;

public class OrderPublisher {
    private final SqsClient sqsClient;
    private final String paymentQueueUrl;
    private static final Logger log = LoggerFactory.getLogger(OrderPublisher.class);

    public OrderPublisher(SqsClient sqsClient, String paymentQueueUrl) {
        log.info("Initializing OrderPublisher");
        this.sqsClient = sqsClient;
        this.paymentQueueUrl = paymentQueueUrl;
    }

    @Tracing
    public void publishPaymentRequest(String orderId) {
        try {
            log.info("Publishing payment request for order: {}", orderId);
            SendMessageRequest request = SendMessageRequest.builder()
                    .queueUrl(paymentQueueUrl)
                    .messageBody(orderId)
                    .build();
            SendMessageResponse response = sqsClient.sendMessage(request);
            log.info("Payment request published with message ID: {}", response.messageId());
        } catch (Exception e) {
            throw new PaymentPublishException("Failed to publish payment request", e);
        }
    }

    // Optional: Batch publishing for multiple orders
    @Tracing
    public void publishPaymentRequests(List<String> orderIds) {
        orderIds.forEach(this::publishPaymentRequest);
    }
}