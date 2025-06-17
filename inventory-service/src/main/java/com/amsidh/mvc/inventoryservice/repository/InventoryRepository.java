package com.amsidh.mvc.inventoryservice.repository;

import com.amsidh.mvc.inventoryservice.entity.InventoryItem;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.util.List;
import java.util.Map;

public class InventoryRepository {
    private final DynamoDbClient dynamoDb;
    private final String inventoryTableName = "Inventory";

    private static final Logger log = LoggerFactory.getLogger(InventoryRepository.class);

    public InventoryRepository(DynamoDbClient dynamoDb) {
        this.dynamoDb = dynamoDb;
    }

    public InventoryItem getItem(String productId) {
        log.info("Fetching item for productId: " + productId);
        GetItemResponse response = dynamoDb.getItem(GetItemRequest.builder()
                .tableName(inventoryTableName)
                .key(Map.of("productId", AttributeValue.builder().s(productId).build()))
                .build());

        return InventoryItem.fromMap(response.item());
    }

    public void updateItem(InventoryItem item) {
        log.info("Updating item for productId: " + item.getProductId());
        dynamoDb.updateItem(UpdateItemRequest.builder()
                .tableName(inventoryTableName)
                .key(Map.of("productId", AttributeValue.builder().s(item.getProductId()).build()))
                .updateExpression("SET quantity = :qty")
                .expressionAttributeValues(Map.of(
                        ":qty", AttributeValue.builder().n(String.valueOf(item.getQuantity())).build()
                ))
                .build());
    }

    public String getOrderItems(String orderId) {
        log.info("Fetching order items for orderId: " + orderId);
        try {
            // Fetch the order from the Orders table
            String ordersTableName = "Orders";
            GetItemResponse response = dynamoDb.getItem(GetItemRequest.builder()
                    .tableName(ordersTableName)
                    .key(Map.of("orderId", AttributeValue.builder().s(orderId).build()))
                    .build());

            Map<String, AttributeValue> item = response.item();

            if (item == null || !item.containsKey("items")) {
                throw new RuntimeException("Order not found or 'items' not present for ID: " + orderId);
            }

            // Get the 'items' attribute (a List of Maps)
            List<AttributeValue> itemList = item.get("items").l();

            // Convert to JSON string
            ObjectMapper mapper = new ObjectMapper();
            return mapper.writeValueAsString(itemList.stream()
                    .map(AttributeValue::m) // Each item is a Map<String, AttributeValue>
                    .map(map -> map.entrySet().stream()
                            .collect(java.util.stream.Collectors.toMap(
                                    Map.Entry::getKey,
                                    e -> {
                                        AttributeValue val = e.getValue();
                                        if (val.s() != null) return val.s();
                                        if (val.n() != null) return Integer.parseInt(val.n());
                                        return null;
                                    }
                            ))
                    )
                    .toList());

        } catch (Exception e) {
            log.error("Error fetching order items for ID: {}", orderId, e);
        }
        return null;
    }
}