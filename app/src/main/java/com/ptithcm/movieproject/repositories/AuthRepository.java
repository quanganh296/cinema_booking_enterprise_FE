package com.ptithcm.movieproject.repositories;

import com.ptithcm.movieproject.api.ApiClient;
import com.ptithcm.movieproject.api.MovieBookingApi;
import com.ptithcm.movieproject.models.LoginRequest;
import com.ptithcm.movieproject.models.RegisterRequest;
import com.ptithcm.movieproject.models.RefreshTokenRequest;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.LoginResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {

    private final MovieBookingApi api;

    public AuthRepository() {
        this.api = ApiClient.getInstance().getApi();
    }

    public void register(RegisterRequest request, RepositoryCallback<Void> callback) {
        api.register(request).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<Void> body = response.body();
                    if (body.isSuccess()) {
                        callback.onSuccess(null);
                    } else {
                        callback.onError(body.getMessage());
                    }
                } else {
                    callback.onError("Đăng ký không thành công (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                callback.onError(t.getLocalizedMessage());
            }
        });
    }

    public void login(LoginRequest request, RepositoryCallback<LoginResponse> callback) {
        api.login(request).enqueue(new Callback<ApiResponse<LoginResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<LoginResponse>> call, Response<ApiResponse<LoginResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<LoginResponse> body = response.body();
                    if (body.isSuccess() && body.getData() != null) {
                        LoginResponse loginData = body.getData();
                        ApiClient.getInstance().setAuthToken(loginData.getAccessToken());
                        callback.onSuccess(loginData);
                    } else {
                        callback.onError(body.getMessage());
                    }
                } else {
                    callback.onError("Đăng nhập không thành công (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<LoginResponse>> call, Throwable t) {
                callback.onError(t.getLocalizedMessage());
            }
        });
    }

    public void logout(String refreshToken, RepositoryCallback<Void> callback) {
        api.logout(new RefreshTokenRequest(refreshToken)).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                ApiClient.getInstance().clearAuthToken();
                callback.onSuccess(null);
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                ApiClient.getInstance().clearAuthToken();
                callback.onSuccess(null); // Return success anyway to clear screen
            }
        });
    }
}
