package com.ptithcm.movieproject;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.ptithcm.movieproject.api.ApiClient;
import com.ptithcm.movieproject.api.AuthApi;
import com.ptithcm.movieproject.models.RegisterRequest;
import com.ptithcm.movieproject.response.ApiResponse;

import org.json.JSONArray;
import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {
    private static final String TAG = "RegisterActivity";
    private EditText etFullName, etEmail, etPassword, etConfirmPassword, etPhone;
    private Button btnRegister;
    private TextView tvBackToLogin;
    private AuthApi authApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        authApi = ApiClient.getClient(this).create(AuthApi.class);

        etFullName = findViewById(R.id.etRegFullName);
        etEmail = findViewById(R.id.etRegEmail);
        etPhone = findViewById(R.id.etRegPhone);
        etPassword = findViewById(R.id.etRegPassword);
        etConfirmPassword = findViewById(R.id.etRegConfirmPassword);
        btnRegister = findViewById(R.id.btnDoRegister);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        btnRegister.setOnClickListener(v -> {
            String name = etFullName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();
            String confirmPass = etConfirmPassword.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (pass.length() < 8) {
                Toast.makeText(this, "Mật khẩu phải có ít nhất 8 ký tự!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!pass.equals(confirmPass)) {
                Toast.makeText(this, "Mật khẩu xác nhận không khớp!", Toast.LENGTH_SHORT).show();
                return;
            }

            performRegister(name, email, phone, pass);
        });

        tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void performRegister(String name, String email, String phone, String pass) {
        RegisterRequest request = new RegisterRequest(name, email, phone, pass);

        // Kiểm tra JSON thực tế gửi đi trong Logcat (Filter: API_REQUEST)
        Log.d("API_REQUEST", new com.google.gson.Gson().toJson(request));

        authApi.register(request).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(RegisterActivity.this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    try {
                        String errorBody = response.errorBody().string();
                        Log.e("API_ERROR", errorBody);
                        
                        // Cố gắng lấy message lỗi chi tiết từ server
                        String message = "Đăng ký thất bại";
                        try {
                            JSONObject jsonObject = new JSONObject(errorBody);
                            if (jsonObject.has("errors")) {
                                JSONArray errors = jsonObject.getJSONArray("errors");
                                if (errors.length() > 0) message = errors.getString(0);
                            } else if (jsonObject.has("message")) {
                                message = jsonObject.getString("message");
                            }
                        } catch (Exception ignored) {}
                        
                        Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        Toast.makeText(RegisterActivity.this, "Lỗi: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                Log.e("API_FAILURE", t.getMessage() != null ? t.getMessage() : "Unknown error");
                Toast.makeText(RegisterActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
