package com.example.inventoryapp.models;

import com.google.gson.annotations.SerializedName;
import java.util.Date;

public class InventoryModel {
    @SerializedName("id")
    private Long id;
    @SerializedName("name")
    private String name;
    @SerializedName("location")
    private String location;
    @SerializedName("creatorID")
    private String creatorID;
    @SerializedName("description")
    private String description;
    @SerializedName("lastEvent")
    private Date lastEvent;

    private Integer userCount;
    private Integer itemCount;

    public InventoryModel(String name, String location, String creatorID, String description, Date lastEvent, Integer userCount, Integer itemCount) {
        this.name = name;
        this.location = location;
        this.creatorID = creatorID;
        this.description = description;
        this.lastEvent = lastEvent;
        this.userCount = userCount;
        this.itemCount = itemCount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getCreatorID() {
        return creatorID;
    }

    public void setCreatorID(String creatorID) {
        this.creatorID = creatorID;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getLastEvent() {
        return lastEvent;
    }

    public void setLastEvent(Date lastEvent) {
        this.lastEvent = lastEvent;
    }

    public Integer getUserCount() {
        return userCount;
    }

    public void setUserCount(Integer userCount) {
        this.userCount = userCount;
    }

    public Integer getItemCount() {
        return itemCount;
    }

    public void setItemCount(Integer itemCount) {
        this.itemCount = itemCount;
    }
}
