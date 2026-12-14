package com.example.inventoryapp;

public class InventoryModel {
    long id;
    String inventoryName;
    String totalItems;
    String location;
    String description;
    String lastEvent;

    public InventoryModel(String inventoryName, String quantity, String location, String lastEvent, String description,long itemID) {
        this.inventoryName = inventoryName;
        this.totalItems = quantity;
        this.location = location;
        this.lastEvent = lastEvent;
        this.description = description;
        this.id = itemID;
    }

    public String getInventoryName() {
        return inventoryName;
    }

    public String getTotalItems() {
        return totalItems;
    }

    public Long getID() {
        return id;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription(){
        return description;
    }

    public String getLastEvent() {
        return lastEvent;
    }
}
