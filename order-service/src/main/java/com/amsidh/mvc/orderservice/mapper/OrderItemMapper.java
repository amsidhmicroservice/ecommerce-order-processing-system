package com.amsidh.mvc.orderservice.mapper;

import com.amsidh.mvc.orderservice.dto.OrderItemDTO;
import com.amsidh.mvc.orderservice.entity.OrderItemEntity;

public class OrderItemMapper {
    public static OrderItemEntity toEntity(OrderItemDTO dto) {
        OrderItemEntity entity = new OrderItemEntity();
        entity.setProductId(dto.getProductId());
        entity.setName(dto.getName());
        entity.setQuantity(dto.getQuantity());
        entity.setUnitPrice(dto.getUnitPrice());
        entity.setTaxRate(dto.getTaxRate());
        return entity;
    }
}