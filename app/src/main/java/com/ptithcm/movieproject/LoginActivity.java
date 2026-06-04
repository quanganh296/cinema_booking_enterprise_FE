package com.ptithcm.movieproject;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.ptithcm.movieproject.models.LoginRequest;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.LoginResponse;
import com.ptithcm.movieproject.storage.TokenManager;
import com.ptithcm.movieproject.viewmodels.AuthViewModel;

public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "LoginActivity";
    private EditText etEmail, etPassword;
    private Button btnLogin, btnRegister;
    private AuthViewModel authViewModel;
    private TokenManager tokenManager;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedActivityState) {
        super.onCreate(savedActivityState);
        
        tokenManager = TokenManager.getInstance(this);
        
        // If already logged in, redirect to MainActivity directly
        if (tokenManager.getAccessToken() != null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Đang đăng nhập...");
        progressDialog.setCancelable(false);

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
        progressDialog.show();
        authViewModel.login(email, pass).observe(this, apiResponse -> {
            progressDialog.dismiss();
            if (apiResponse != null && apiResponse.success && apiResponse.data != null) {
                LoginResponse data = apiResponse.data;
                
                // Save tokens
                tokenManager.saveTokens(data.accessToken, data.refreshToken);
                
                // Save user details
                if (data.user != null) {
                    tokenManager.saveUser(
                            data.user.id,
                            data.user.roleId,
                            data.user.email,
                            data.user.fullName,
                            data.user.phone
                    );
                }
                
                Toast.makeText(LoginActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();
            } else {
                String errorMsg = (apiResponse != null && apiResponse.message != null) 
                        ? apiResponse.message : "Đăng nhập thất bại. Vui lòng kiểm tra lại!";
                Toast.makeText(LoginActivity.this, errorMsg, Toast.LENGTH_LONG).show();
            }
        });
    }
}