package com.example.inventoryapp.models;

import com.google.gson.annotations.SerializedName;

public class AuthModel {
    @SerializedName("token")
    private String token;

    public AuthModel(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
