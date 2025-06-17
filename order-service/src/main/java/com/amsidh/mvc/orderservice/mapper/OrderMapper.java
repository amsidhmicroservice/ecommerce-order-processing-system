package com.amsidh.mvc.orderservice.mapper;

import com.amsidh.mvc.orderservice.dto.OrderRequestDTO;
import com.amsidh.mvc.orderservice.dto.OrderResponseDTO;
import com.amsidh.mvc.orderservice.entity.OrderEntity;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;

public class OrderMapper {
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    public static OrderRequestDTO parseOrderRequest(String json) throws IOException {
        return objectMapper.readValue(json, OrderRequestDTO.class);
    }

    public static OrderResponseDTO toResponseDTO(OrderEntity entity) {
        return new OrderResponseDTO(
                entity.getOrderId(),
                entity.getStatus(),
                entity.getCreatedAt()
        );
    }

    public static String toJson(Object object) throws JsonProcessingException {
        return objectMapper.writeValueAsString(object);
    }
}