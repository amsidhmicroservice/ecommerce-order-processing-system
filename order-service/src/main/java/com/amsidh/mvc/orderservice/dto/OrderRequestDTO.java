package com.amsidh.mvc.orderservice.dto;

import com.amsidh.mvc.orderservice.dto.payment.PaymentMethodDTO;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public final class OrderRequestDTO {
    private final String userId;
    private final List<OrderItemDTO> items;
    private final PaymentMethodDTO paymentMethod;

    @JsonCreator
    public OrderRequestDTO(
            @JsonProperty("userId") String userId,
            @JsonProperty("items") List<OrderItemDTO> items,
            @JsonProperty("paymentMethod") PaymentMethodDTO paymentMethod) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID cannot be empty");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain items");
        }
        this.userId = userId;
        this.items = items;
        this.paymentMethod = paymentMethod;
    }

    public String getUserId() { return userId; }
    public List<OrderItemDTO> getItems() { return items; }
    public PaymentMethodDTO getPaymentMethod() { return paymentMethod; }
}
