package com.amsidh.mvc.inventoryservice.controller;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amsidh.mvc.inventoryservice.dto.EventBridgeEvent;
import com.amsidh.mvc.inventoryservice.dto.PaymentDto;
import com.amsidh.mvc.inventoryservice.service.InventoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

import java.util.Map;

public class InventoryLambda implements RequestHandler<Map<String, Object>, Void> {

    private static final ObjectMapper mapper = new ObjectMapper();
    private final InventoryService inventoryService;
    private static final Logger log = LoggerFactory.getLogger(InventoryLambda.class);

    public InventoryLambda() {
        log.info("Initializing InventoryLambda");
        DynamoDbClient dynamoDb = DynamoDbClient.create();
        this.inventoryService = new InventoryService(dynamoDb);
    }

    @Override
    public Void handleRequest(Map<String, Object> event, Context context) {
        log.info("Received event: {}", event);
        final LambdaLogger logger = context.getLogger();
        EventBridgeEvent eventBridgeEvent = mapper.convertValue(event, EventBridgeEvent.class);
        log.info("eventBridgeEvent: {}", eventBridgeEvent);

        try {
            // Convert 'detail' (Map<String, Object>) to JSON string
            PaymentDto paymentDto = mapper.convertValue(eventBridgeEvent.getDetail(), PaymentDto.class);
            // Pass JSON string to service
            inventoryService.processInventoryUpdate(paymentDto);
            log.info("Inventory updated successfully");
        } catch (Exception e) {
            logger.log("Error processing event: " + e.getMessage());
            log.error("Error processing event: {}", e.getMessage(), e);
        }
        return null;
    }
}