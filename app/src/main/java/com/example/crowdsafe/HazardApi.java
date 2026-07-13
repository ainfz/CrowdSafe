package com.example.crowdsafe;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;

public interface HazardApi {

    // ==========================
    // Load all hazards
    // ==========================
    @GET("get_hazards.php")
    Call<ApiResponse> getHazards();

    // ==========================
    // Load current user's reports
    // ==========================
    @GET("get_my_reports.php")
    Call<ApiResponse> getMyReports(
            @Query("userName") String userName
    );

    // ==========================
    // Add new hazard
    // ==========================
    @Multipart
    @POST("add_hazard.php")
    Call<ApiResponse> reportHazard(

            @Part MultipartBody.Part photo,

            @Part("userId") RequestBody userId,

            @Part("userName") RequestBody userName,

            @Part("dateTime") RequestBody dateTime,

            @Part("userAgent") RequestBody userAgent,

            @Part("locationName") RequestBody locationName,

            @Part("latitude") RequestBody latitude,

            @Part("longitude") RequestBody longitude,

            @Part("category") RequestBody category,

            @Part("severity") RequestBody severity,

            @Part("description") RequestBody description
    );

    // ==========================
    // Update report
    // ==========================
    @POST("update_hazard.php")
    Call<ApiResponse> updateHazard(@Body Hazard hazard);

    // ==========================
    // Delete report
    // ==========================
    @POST("delete_hazard.php")
    Call<ApiResponse> deleteHazard(@Body Hazard hazard);



}