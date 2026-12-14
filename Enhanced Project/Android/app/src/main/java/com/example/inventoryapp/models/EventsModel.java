package com.example.inventoryapp.models;
import com.google.gson.annotations.SerializedName;
import java.util.Date;
public class EventsModel {
    @SerializedName("id")
    private Long id;
    @SerializedName("inventoryID")
    private String inventoryID;
    @SerializedName("itemID")
    private String itemID;
    @SerializedName("event")
    private String event;
    @SerializedName("timestamp")
    private Date timestamp;

    public EventsModel(String inventoryID, String itemID, String event, Date timestamp) {
        this.inventoryID = inventoryID;
        this.itemID = itemID;
        this.event = event;
        this.timestamp = timestamp;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getInventoryID() {
        return inventoryID;
    }

    public void setInventoryID(String inventoryID) {
        this.inventoryID = inventoryID;
    }

    public String getItemID() {
        return itemID;
    }

    public void setItemID(String itemID) {
        this.itemID = itemID;
    }

    public String getEvent() {
        return event;
    }

    public void setEvent(String event) {
        this.event = event;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
}