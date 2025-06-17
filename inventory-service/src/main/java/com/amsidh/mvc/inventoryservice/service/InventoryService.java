package com.amsidh.mvc.inventoryservice.service;

import com.amsidh.mvc.inventoryservice.dto.PaymentDto;
import com.amsidh.mvc.inventoryservice.entity.InventoryItem;
import com.amsidh.mvc.inventoryservice.repository.InventoryRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

public class InventoryService {
    private final InventoryRepository repository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

    public InventoryService(DynamoDbClient dynamoDbClient) {
        log.info("Initializing InventoryService");
        this.repository = new InventoryRepository(dynamoDbClient);
    }

    public void processInventoryUpdate(PaymentDto paymentDto) {
        log.info("Processing inventory update for order: {}", paymentDto.getOrderId());
        try {
            String orderId = paymentDto.getOrderId();
            JsonNode items = objectMapper.readTree(repository.getOrderItems(orderId));

            items.forEach(item -> {
                InventoryItem inventoryItem = repository.getItem(item.get("productId").asText());
                inventoryItem.setQuantity(inventoryItem.getQuantity() - item.get("quantity").asInt());
                repository.updateItem(inventoryItem);

                if (inventoryItem.getQuantity() < 10) {
                    // Trigger low stock alert
                    log.info("Low stock alert for product: {}", inventoryItem.getProductId());
                }
            });
        } catch (Exception e) {
            log.error("Error processing inventory update for order: {}", paymentDto.getOrderId(), e);
        }
    }
}