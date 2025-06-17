package com.amsidh.mvc.orderservice.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class OrderItemDTO {
    private final String productId;
    private final String name;
    private final int quantity;
    private final double unitPrice;
    private final double taxRate;

    @JsonCreator
    public OrderItemDTO(
            @JsonProperty("productId") String productId,
            @JsonProperty("name") String name,
            @JsonProperty("quantity") int quantity,
            @JsonProperty("unitPrice") double unitPrice,
            @JsonProperty("taxRate") double taxRate) {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Product ID cannot be empty");
        }
        this.productId = productId;
        this.name = name;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.taxRate = taxRate;
    }

    // Getters
    public String getProductId() { return productId; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public double getTaxRate() { return taxRate; }
}