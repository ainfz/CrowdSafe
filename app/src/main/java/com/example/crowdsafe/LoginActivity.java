package com.example.crowdsafe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegisterLink;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        if (sessionManager.isLoggedIn()) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvRegisterLink = findViewById(R.id.tv_register_link);

        btnLogin.setOnClickListener(v -> loginUser());

        tvRegisterLink.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class))
        );
    }

    private void loginUser() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = new User(email, password);

        UserApi api = RetrofitClient.getClient().create(UserApi.class);

        api.login(user).enqueue(new Callback<ApiResponse>() {

            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(LoginActivity.this,
                            "Server Error : " + response.code(),
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                ApiResponse apiResponse = response.body();

                if (apiResponse.isSuccess()) {

                    User loggedUser = apiResponse.getUser();

                    // Save login session
                    sessionManager.createLoginSession(
                            loggedUser.getId(),
                            loggedUser.getName(),
                            loggedUser.getEmail()
                    );

                    // Save profile picture if available
                    if (loggedUser.getProfilePic() != null &&
                            !loggedUser.getProfilePic().isEmpty()) {

                        sessionManager.saveProfilePic(
                                loggedUser.getProfilePic()
                        );
                    }

                    Toast.makeText(LoginActivity.this,
                            "Login Successful",
                            Toast.LENGTH_SHORT).show();

                    Intent intent =
                            new Intent(LoginActivity.this, MainActivity.class);

                    startActivity(intent);
                    finish();

                } else {

                    Toast.makeText(LoginActivity.this,
                            apiResponse.getMessage(),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {

                Toast.makeText(LoginActivity.this,
                        "Network Error : " + t.getMessage(),
                        Toast.LENGTH_LONG).show();

                t.printStackTrace();
            }
        });
    }
}