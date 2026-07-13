package com.example.crowdsafe;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ApiResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("hazards")
    private List<Hazard> hazards;

    @SerializedName("user")
    private User user;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public List<Hazard> getHazards() {
        return hazards;
    }

    public User getUser() {
        return user;
    }
}