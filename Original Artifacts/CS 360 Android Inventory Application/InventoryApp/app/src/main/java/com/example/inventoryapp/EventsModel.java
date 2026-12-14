package com.example.inventoryapp;

public class EventsModel {
    long id;
    String inventory;
    String itemName;
    String event;
    String timestamp;

    public EventsModel(long id, String inventory, String itemName, String event, String timestamp) {
        this.id = id;
        this.inventory = inventory;
        this.itemName = itemName;
        this.event = event;
        this.timestamp = timestamp;
    }

    public long getId() {
        return id;
    }

    public String getInventory() {
        return inventory;
    }

    public String getItemName() {
        return itemName;
    }

    public String getEvent() {
        return event;
    }

    public String getTimestamp() {
        return timestamp;
    }
}