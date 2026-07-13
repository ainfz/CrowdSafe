package com.example.crowdsafe;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private static final String TAG = "ProfileActivity";
    private static final int STORAGE_PERMISSION = 101;

    private TextView tvName;
    private TextView tvEmail;

    private ImageView ivProfile;
    private ImageView ivUpdatePic;

    private Button btnMyReports;
    private Button btnSettings;
    private Button btnLogout;

    private FloatingActionButton fabBack;

    private SessionManager sessionManager;

    private Uri selectedImageUri;

    /**
     * Image Picker
     */
    private final ActivityResultLauncher<Intent> pickImageLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK &&
                                result.getData() != null &&
                                result.getData().getData() != null) {
                            selectedImageUri = result.getData().getData();
                            if (ivUpdatePic != null) {
                                Glide.with(ProfileActivity.this)
                                        .load(selectedImageUri)
                                        .circleCrop()
                                        .placeholder(R.drawable.ic_user_profile)
                                        .listener(new com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable>() {
                                            @Override
                                            public boolean onLoadFailed(com.bumptech.glide.load.engine.GlideException e, Object model, com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target, boolean isFirstResource) {
                                                ivUpdatePic.setPadding(40, 40, 40, 40);
                                                return false;
                                            }
                                            @Override
                                            public boolean onResourceReady(android.graphics.drawable.Drawable resource, Object model, com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target, com.bumptech.glide.load.DataSource dataSource, boolean isFirstResource) {
                                                ivUpdatePic.setPadding(0, 0, 0, 0);
                                                return false;
                                            }
                                        })
                                        .into(ivUpdatePic);
                            }
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sessionManager = new SessionManager(this);

        tvName = findViewById(R.id.tv_profile_name);
        tvEmail = findViewById(R.id.tv_profile_email);
        ivProfile = findViewById(R.id.iv_profile_pic);

        btnMyReports = findViewById(R.id.btn_my_reports);
        btnSettings = findViewById(R.id.btn_settings);
        btnLogout = findViewById(R.id.btn_logout);
        fabBack = findViewById(R.id.fab_back);

        updateUI();

        btnMyReports.setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, MyReportsActivity.class));
        });

        btnSettings.setOnClickListener(v -> {
            selectedImageUri = null;
            showUpdateDialog();
        });

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        fabBack.setOnClickListener(v -> finish());
    }

    /**
     * Refresh Profile Information
     */
    private void updateUI() {
        tvName.setText(sessionManager.getUserName());
        tvEmail.setText(sessionManager.getUserEmail());

        String photo = sessionManager.getUserPic();
        Log.d(TAG, "Photo = " + photo);

        if (photo != null && !photo.isEmpty()) {
            String imageUrl;
            if (photo.startsWith("http")) {
                imageUrl = photo;
            } else {
                imageUrl = RetrofitClient.IMAGE_URL + photo;
            }

            Log.d(TAG, "Loading = " + imageUrl);

            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_user_profile)
                    .error(R.drawable.ic_user_profile)
                    .circleCrop()
                    .listener(new com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable>() {
                        @Override
                        public boolean onLoadFailed(com.bumptech.glide.load.engine.GlideException e, Object model, com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target, boolean isFirstResource) {
                            ivProfile.setPadding(48, 48, 48, 48);
                            return false;
                        }
                        @Override
                        public boolean onResourceReady(android.graphics.drawable.Drawable resource, Object model, com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target, com.bumptech.glide.load.DataSource dataSource, boolean isFirstResource) {
                            ivProfile.setPadding(0, 0, 0, 0);
                            return false;
                        }
                    })
                    .into(ivProfile);
        } else {
            ivProfile.setImageResource(R.drawable.ic_user_profile);
            ivProfile.setPadding(48, 48, 48, 48); // Set padding for placeholder
        }
    }

    /**
     * Show Update Profile Dialog
     */
    private void showUpdateDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_update_profile, null);

        EditText etName = view.findViewById(R.id.et_update_name);
        EditText etEmail = view.findViewById(R.id.et_update_email);
        EditText etPassword = view.findViewById(R.id.et_update_password);
        ivUpdatePic = view.findViewById(R.id.iv_update_profile_pic);
        View cardPic = view.findViewById(R.id.card_update_pic);
        Button btnUpdate = view.findViewById(R.id.btn_update_profile);
        Button btnCancel = view.findViewById(R.id.btn_cancel_profile);

        etName.setText(sessionManager.getUserName());
        etEmail.setText(sessionManager.getUserEmail());

        String photo = sessionManager.getUserPic();
        if (photo != null && !photo.isEmpty()) {
            String imageUrl;
            if (photo.startsWith("http")) {
                imageUrl = photo;
            } else {
                imageUrl = RetrofitClient.IMAGE_URL + photo;
            }
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_user_profile)
                    .error(R.drawable.ic_user_profile)
                    .circleCrop()
                    .listener(new com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable>() {
                        @Override
                        public boolean onLoadFailed(com.bumptech.glide.load.engine.GlideException e, Object model, com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target, boolean isFirstResource) {
                            ivUpdatePic.setPadding(40, 40, 40, 40);
                            return false;
                        }
                        @Override
                        public boolean onResourceReady(android.graphics.drawable.Drawable resource, Object model, com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target, com.bumptech.glide.load.DataSource dataSource, boolean isFirstResource) {
                            ivUpdatePic.setPadding(0, 0, 0, 0);
                            return false;
                        }
                    })
                    .into(ivUpdatePic);
        } else {
            ivUpdatePic.setImageResource(R.drawable.ic_user_profile);
            ivUpdatePic.setPadding(40, 40, 40, 40);
        }

        cardPic.setOnClickListener(v -> checkStoragePermission());

        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();

        btnUpdate.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError("Name is required");
                return;
            }
            if (email.isEmpty()) {
                etEmail.setError("Email is required");
                return;
            }

            if (selectedImageUri != null) {
                uploadProfilePic(selectedImageUri);
            }

            updateProfileOnServer(name, email, password);

            dialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void checkStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES}, STORAGE_PERMISSION);
            } else {
                openGallery();
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, STORAGE_PERMISSION);
            } else {
                openGallery();
            }
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickImageLauncher.launch(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                Toast.makeText(this, "Permission denied.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void uploadProfilePic(Uri imageUri) {
        MultipartBody.Part imagePart = prepareImagePart("profilePic", imageUri);
        if (imagePart == null) {
            Toast.makeText(this, "Unable to prepare image.", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = sessionManager.getUserId();
        RequestBody userIdPart = RequestBody.create(userId, MediaType.parse("text/plain"));
        UserApi api = RetrofitClient.getClient().create(UserApi.class);

        Log.d(TAG, "Uploading photo...");
        Log.d(TAG, "User ID = " + userId);
        api.updateProfilePic(userIdPart, imagePart).enqueue(new Callback<ApiResponse>() {

            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    User updatedUser = response.body().getUser();
                    if (updatedUser != null && updatedUser.getProfilePic() != null) {
                        sessionManager.saveProfilePic(updatedUser.getProfilePic());
                        updateUI();
                    }
                    Toast.makeText(ProfileActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                } else {
                    String error = response.body() != null ? response.body().getMessage() : "Photo upload failed";
                    Toast.makeText(ProfileActivity.this, error, Toast.LENGTH_LONG).show();
                }

                Log.d(TAG, "Response success = " + response.isSuccessful());

                if (response.body() != null) {
                    Log.d(TAG, "Message = " + response.body().getMessage());

                    if (response.body().getUser() != null) {
                        Log.d(TAG, "ProfilePic = " + response.body().getUser().getProfilePic());
                    }
                }

            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Toast.makeText(ProfileActivity.this, t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private MultipartBody.Part prepareImagePart(String partName, Uri fileUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(fileUri);
            if (inputStream == null) return null;

            File file = new File(getCacheDir(), "profile_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream outputStream = new FileOutputStream(file);
            byte[] buffer = new byte[4096];
            int length;
            while ((length = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.flush();
            outputStream.close();
            inputStream.close();

            RequestBody requestFile = RequestBody.create(file, MediaType.parse("image/*"));
            return MultipartBody.Part.createFormData(partName, file.getName(), requestFile);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void updateProfileOnServer(String name, String email, String password) {
        User user = new User(sessionManager.getUserId(), name, email, password);
        UserApi api = RetrofitClient.getClient().create(UserApi.class);

        api.updateProfile(user).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    sessionManager.saveUser(sessionManager.getUserId(), name, email);
                    updateUI();
                    Toast.makeText(ProfileActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                } else {
                    String message = response.body() != null ? response.body().getMessage() : "Update failed";
                    Toast.makeText(ProfileActivity.this, message, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Toast.makeText(ProfileActivity.this, t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
