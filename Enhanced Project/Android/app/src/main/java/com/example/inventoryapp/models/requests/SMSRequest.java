package com.example.inventoryapp.models.requests;

import com.google.gson.annotations.SerializedName;

public class SMSRequest {

    @SerializedName("notifications")
    private Boolean notifications;

    public SMSRequest(Boolean notifications) {
        this.notifications = notifications;
    }

    public Boolean getNotifications() {
        return notifications;
    }

    public void setNotifications(Boolean notifications) {
        this.notifications = notifications;
    }
}
