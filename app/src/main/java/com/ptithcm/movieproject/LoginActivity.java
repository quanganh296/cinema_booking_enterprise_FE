package com.ptithcm.movieproject;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.ptithcm.movieproject.api.ApiClient;
import com.ptithcm.movieproject.api.AuthApi;
import com.ptithcm.movieproject.models.LoginRequest;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.LoginResponse;
import com.ptithcm.movieproject.storage.TokenManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "API_DEBUG";
    private EditText etEmail, etPassword;
    private Button btnLogin, btnRegister;
    private AuthApi authApi;
    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedActivityState) {
        super.onCreate(savedActivityState);
        setContentView(R.layout.activity_login);

        authApi = ApiClient.getClient(this).create(AuthApi.class);
        tokenManager = TokenManager.getInstance(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập Email và Mật khẩu!", Toast.LENGTH_SHORT).show();
                return;
            }
            performLogin(email, pass);
        });

        btnRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void performLogin(String email, String pass) {
        LoginRequest request = new LoginRequest(email, pass);

        // Xem dữ liệu gửi đi trong Logcat (Filter: API_DEBUG)
        Log.d(TAG, "LOGIN REQUEST: " + new com.google.gson.Gson().toJson(request));

        authApi.login(request).enqueue(new Callback<ApiResponse<LoginResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<LoginResponse>> call, Response<ApiResponse<LoginResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<LoginResponse> apiResponse = response.body();
                    Log.d(TAG, "LOGIN SUCCESS: " + new com.google.gson.Gson().toJson(apiResponse));

                    if (apiResponse.success && apiResponse.data != null) {
                        tokenManager.saveToken(apiResponse.data.getAccessToken());
                        Toast.makeText(LoginActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, apiResponse.message, Toast.LENGTH_LONG).show();
                    }
                } else {
                    try {
                        // ĐỌC LỖI CHI TIẾT TỪ SERVER TẠI ĐÂY
                        String errorMsg = response.errorBody() != null ? response.errorBody().string() : "No error body";
                        Log.e(TAG, "SERVER ERROR (500): " + errorMsg);
                        Toast.makeText(LoginActivity.this, "Lỗi Server (500). Xem Logcat!", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<LoginResponse>> call, Throwable t) {
                Log.e(TAG, "CONNECTION FAILED: " + t.getMessage());
                Toast.makeText(LoginActivity.this, "Không thể kết nối đến Server!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}