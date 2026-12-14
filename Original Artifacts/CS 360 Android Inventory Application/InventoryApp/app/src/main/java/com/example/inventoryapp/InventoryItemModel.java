package com.example.inventoryapp;

public class InventoryItemModel {
    Long id;
    String itemName;
    String quantity;

    public InventoryItemModel(String itemName, String itemQuantity, Long itemID) {
        this.itemName = itemName;
        this.quantity = itemQuantity;
        this.id = itemID;
    }

    public String getItemName() {
        return itemName;
    }

    public String getQuantity() {
        return quantity;
    }

    public Long getID() {
        return id;
    }
}
