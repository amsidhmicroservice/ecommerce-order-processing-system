package com.amsidh.mvc.orderservice.service;

import com.amsidh.mvc.orderservice.dto.OrderRequestDTO;
import com.amsidh.mvc.orderservice.dto.OrderResponseDTO;
import com.amsidh.mvc.orderservice.entity.OrderEntity;
import com.amsidh.mvc.orderservice.mapper.OrderItemMapper;
import com.amsidh.mvc.orderservice.mapper.OrderMapper;
import com.amsidh.mvc.orderservice.mapper.PaymentMethodMapper;
import com.amsidh.mvc.orderservice.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.lambda.powertools.tracing.Tracing;

import java.time.Instant;
import java.util.UUID;
import java.util.stream.Collectors;

public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderPublisher orderPublisher;
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    public OrderService(OrderRepository orderRepository, OrderPublisher orderPublisher) {
        log.info("Initializing OrderService");
        this.orderRepository = orderRepository;
        this.orderPublisher = orderPublisher;
    }

    @Tracing
    public OrderResponseDTO processOrder(OrderRequestDTO request) {
        log.info("Processing order: {}", request);
        OrderEntity order = new OrderEntity();
        order.setOrderId(UUID.randomUUID().toString());
        order.setUserId(request.getUserId());
        order.setItems(request.getItems().stream()
                .map(OrderItemMapper::toEntity)
                .collect(Collectors.toList()));
        order.setPaymentMethod(PaymentMethodMapper.toEntity(request.getPaymentMethod()));
        order.setStatus("CREATED");
        order.setCreatedAt(Instant.now());
        log.info("Save order to DynamoDB: {}", order);
        orderRepository.saveOrder(order);

        // Delegate message publishing to OrderPublisher
        log.info("Publishing payment request for order: {}", order.getOrderId());
        orderPublisher.publishPaymentRequest(order.getOrderId());
        log.info("Payment request published for order: {}", order.getOrderId());
        return OrderMapper.toResponseDTO(order);
    }
}