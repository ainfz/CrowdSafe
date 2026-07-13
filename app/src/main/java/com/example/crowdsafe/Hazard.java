package com.example.crowdsafe;

import com.google.gson.annotations.SerializedName;

public class Hazard {

    @SerializedName("id")
    private int id;

    @SerializedName("userId")
    private String userId;

    @SerializedName("userName")
    private String userName;

    @SerializedName("dateTime")
    private String dateTime;

    @SerializedName("userAgent")
    private String userAgent;

    @SerializedName("locationName")
    private String locationName;

    @SerializedName("latitude")
    private double latitude;

    @SerializedName("longitude")
    private double longitude;

    @SerializedName("severity")
    private String severity;

    @SerializedName("category")
    private String category;

    @SerializedName("description")
    private String description;

    @SerializedName("photo")
    private String photo;

    @SerializedName("status")
    private String status;

    public Hazard(
            int id,
            String userId,
            String userName,
            String dateTime,
            String userAgent,
            String locationName,
            double latitude,
            double longitude,
            String category,
            String severity,
            String description,
            String photo,
            String status
    ) {
        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.dateTime = dateTime;
        this.userAgent = userAgent;
        this.locationName = locationName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.category = category;
        this.severity = severity;
        this.description = description;
        this.photo = photo;
        this.status = status;
    }

    // ==========================
    // Main Constructor (Create Report)
    // ==========================
    public Hazard(
            String userId,
            String userName,
            String dateTime,
            String userAgent,
            String locationName,
            double latitude,
            double longitude,
            String category,
            String description,
            String photo
    ) {
        this.userId = userId;
        this.userName = userName;
        this.dateTime = dateTime;
        this.userAgent = userAgent;
        this.locationName = locationName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.category = category;
        this.description = description;
        this.photo = photo;
    }

    // ==========================
    // Constructor for Delete
    // ==========================
    public Hazard(int id) {
        this.id = id;
    }

    // ==========================
    // Empty Constructor (Optional)
    // ==========================
    public Hazard() {
    }

    // ==========================
    // Getters
    // ==========================

    public int getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getDateTime() {
        return dateTime;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public String getLocationName() {
        return locationName;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public String getCategory() {
        return category;
    }

    public String getSeverity() {
        return severity;
    }

    public String getDescription() {
        return description;
    }

    public String getPhoto() {
        return photo;
    }

    public String getStatus() {
        return status;
    }

    // ==========================
    // Setters (Needed for Edit)
    // ==========================

    public void setId(int id) {
        this.id = id;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

}
