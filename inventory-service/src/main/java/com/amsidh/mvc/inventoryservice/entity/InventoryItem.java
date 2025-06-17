package com.amsidh.mvc.inventoryservice.entity;

import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Map;

public class InventoryItem {
    private String productId;
    private String name;
    private int quantity;

    public InventoryItem() {
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public static InventoryItem fromMap(Map<String, AttributeValue> map) {
        InventoryItem item = new InventoryItem();
        item.setProductId(map.get("productId").s());
        item.setName(map.get("name").s());
        item.setQuantity(Integer.parseInt(map.get("quantity").n()));
        return item;
    }
}