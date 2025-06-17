package com.amsidh.mvc.paymentservice.service;

import com.amsidh.mvc.paymentservice.exception.PaymentProcessingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;
import software.amazon.awssdk.services.sqs.model.SqsException;

import java.util.List;

public class PaymentPublisher {
    private final SqsClient sqsClient;
    private final String queueUrl;
    private static final Logger log = LoggerFactory.getLogger(PaymentPublisher.class);


    public PaymentPublisher(SqsClient sqsClient, String queueUrl) {
       log.info("Initializing PaymentPublisher");
        this.sqsClient = sqsClient;
        this.queueUrl = queueUrl;
    }

    public String publishPaymentNotification(String orderId) {
       log.info("Publishing payment notification for order: {}", orderId);
        try {
            SendMessageRequest request = SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(orderId)
                    .build();

            SendMessageResponse response = sqsClient.sendMessage(request);
            log.info("Payment notification published with message ID: {}", response.messageId());
            return response.messageId();

        } catch (SqsException e) {
            throw new PaymentProcessingException("Failed to publish payment notification", e);
        }
    }

    // For batch processing (optional)
    public void publishBatch(List<String> orderIds) {
        orderIds.forEach(this::publishPaymentNotification);
    }
}