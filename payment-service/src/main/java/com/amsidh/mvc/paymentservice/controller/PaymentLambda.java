package com.amsidh.mvc.paymentservice.controller;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amsidh.mvc.paymentservice.service.PaymentProcessor;
import com.amsidh.mvc.paymentservice.service.PaymentPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.eventbridge.EventBridgeClient;
import software.amazon.awssdk.services.sqs.SqsClient;

public class PaymentLambda implements RequestHandler<SQSEvent, Void> {
    private final PaymentProcessor paymentProcessor;
    private static final Logger log = LoggerFactory.getLogger(PaymentLambda.class);

    public PaymentLambda() {
        log.info("Initializing PaymentLambda");
        DynamoDbClient dynamoDb = DynamoDbClient.create();
        EventBridgeClient eventBridge = EventBridgeClient.create();
        SqsClient sqsClient = SqsClient.create();

        this.paymentProcessor = new PaymentProcessor(
                dynamoDb,
                eventBridge,
                new PaymentPublisher(sqsClient, System.getenv("REFUND_QUEUE_URL")), // New
                System.getenv("PAYMENTS_TABLE"),
                System.getenv("EVENT_BUS_NAME")
        );
    }

    @Override
    public Void handleRequest(SQSEvent event, Context context) {
        log.info("Received event: {}", event);
        event.getRecords().forEach(message -> {
            try {
                String orderId = message.getBody();
                paymentProcessor.processPayment(orderId);
            } catch (Exception e) {
                log.error("Error processing payment: {}", e.getMessage(), e);
                throw new RuntimeException(e);
            }
        });
        return null;
    }
}