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

public interface UserApi {
    @POST("register.php")
    Call<ApiResponse> register(@Body User user);

    @POST("login.php")
    Call<ApiResponse> login(@Body User user);

    @GET("get_user.php")
    Call<ApiResponse> getUserProfile(@Query("id") String userId);

    @POST("update_profile.php")
    Call<ApiResponse> updateProfile(@Body User user);

    @Multipart
    @POST("update_profile_pic.php")
    Call<ApiResponse> updateProfilePic(
            @Part("userId") RequestBody userId,
            @Part MultipartBody.Part profilePic
    );
}
