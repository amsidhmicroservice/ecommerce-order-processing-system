package com.amsidh.mvc.orderservice.repository;

import com.amsidh.mvc.orderservice.entity.OrderEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;
import software.amazon.lambda.powertools.tracing.Tracing;

public class OrderRepository {
    private final DynamoDbTable<OrderEntity> orderTable;
    private static final Logger log = LoggerFactory.getLogger(OrderRepository.class);

    public OrderRepository(DynamoDbEnhancedClient dynamoDbClient) {
        log.info("Initializing OrderRepository");
        this.orderTable = dynamoDbClient.table("Orders", TableSchema.fromBean(OrderEntity.class));
    }

    @Tracing
    public void saveOrder(OrderEntity order) {
        log.info("Saving order: {}", order);
        PutItemEnhancedRequest<OrderEntity> request = PutItemEnhancedRequest.builder(OrderEntity.class)
                .item(order)
                .build();
        orderTable.putItem(request);
        log.info("Order saved: {}", order);
    }

    @Tracing
    public OrderEntity findOrderById(String orderId) {
        log.info("Fetching order by ID: {}", orderId);
        return orderTable.getItem(Key.builder().partitionValue(orderId).build());
    }
}