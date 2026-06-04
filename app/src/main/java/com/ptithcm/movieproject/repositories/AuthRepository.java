package com.ptithcm.movieproject.repositories;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.ptithcm.movieproject.api.ApiClient;
import com.ptithcm.movieproject.api.AuthApi;
import com.ptithcm.movieproject.models.LoginRequest;
import com.ptithcm.movieproject.models.RegisterRequest;
import com.ptithcm.movieproject.models.RefreshTokenRequest;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.LoginResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {
    private final AuthApi authApi;

    public AuthRepository(Context context) {
        this.authApi = ApiClient.getClient(context).create(AuthApi.class);
    }

    public LiveData<ApiResponse<LoginResponse>> login(LoginRequest request) {
        MutableLiveData<ApiResponse<LoginResponse>> loginData = new MutableLiveData<>();
        authApi.login(request).enqueue(new Callback<ApiResponse<LoginResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<LoginResponse>> call, Response<ApiResponse<LoginResponse>> response) {
                if (response.isSuccessful()) {
                    loginData.setValue(response.body());
                } else {
                    ApiResponse<LoginResponse> errorResponse = new ApiResponse<>();
                    errorResponse.success = false;
                    try {
                        errorResponse.message = response.errorBody() != null ? response.errorBody().string() : "Login Failed";
                    } catch (Exception e) {
                        errorResponse.message = "Login Failed";
                    }
                    loginData.setValue(errorResponse);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<LoginResponse>> call, Throwable t) {
                ApiResponse<LoginResponse> errorResponse = new ApiResponse<>();
                errorResponse.success = false;
                errorResponse.message = t.getMessage();
                loginData.setValue(errorResponse);
            }
        });
        return loginData;
    }

    public LiveData<ApiResponse<Void>> register(RegisterRequest request) {
        MutableLiveData<ApiResponse<Void>> registerData = new MutableLiveData<>();
        authApi.register(request).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    registerData.setValue(response.body());
                } else {
                    ApiResponse<Void> errorResponse = new ApiResponse<>();
                    errorResponse.success = false;
                    try {
                        errorResponse.message = response.errorBody() != null ? response.errorBody().string() : "Registration Failed";
                    } catch (Exception e) {
                        errorResponse.message = "Registration Failed";
                    }
                    registerData.setValue(errorResponse);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                ApiResponse<Void> errorResponse = new ApiResponse<>();
                errorResponse.success = false;
                errorResponse.message = t.getMessage();
                registerData.setValue(errorResponse);
            }
        });
        return registerData;
    }

    public LiveData<ApiResponse<Void>> logout(RefreshTokenRequest request) {
        MutableLiveData<ApiResponse<Void>> logoutData = new MutableLiveData<>();
        authApi.logout(request).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    logoutData.setValue(response.body());
                } else {
                    ApiResponse<Void> errorResponse = new ApiResponse<>();
                    errorResponse.success = false;
                    logoutData.setValue(errorResponse);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                ApiResponse<Void> errorResponse = new ApiResponse<>();
                errorResponse.success = false;
                logoutData.setValue(errorResponse);
            }
        });
        return logoutData;
    }
}
