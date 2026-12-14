package com.example.inventoryapp.models;

import com.google.gson.annotations.SerializedName;

public class InventoryItemModel {

    @SerializedName("id")
    private Long id;

    @SerializedName("inventoryID")
    private Long inventoryID;

    @SerializedName("itemName")
    private String itemName;

    @SerializedName("quantity")
    private Integer quantity;

    @SerializedName("description")
    private String description;

    @SerializedName("price")
    private String price;

    public InventoryItemModel(Long inventoryID, String itemName, Integer quantity, String description, String price) {
        this.inventoryID = inventoryID;
        this.itemName = itemName;
        this.quantity = quantity;
        this.description = description;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getInventoryID() {
        return inventoryID;
    }

    public void setInventoryID(Long inventoryID) {
        this.inventoryID = inventoryID;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }
}
