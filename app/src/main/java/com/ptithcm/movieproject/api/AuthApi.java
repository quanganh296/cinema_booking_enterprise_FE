package com.ptithcm.movieproject.api;

import com.ptithcm.movieproject.models.LoginRequest;
import com.ptithcm.movieproject.models.RegisterRequest;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.LoginResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthApi {
    @POST("auth/login")
    Call<ApiResponse<LoginResponse>> login(@Body LoginRequest request);

    @POST("auth/register")
    Call<ApiResponse<Void>> register(@Body RegisterRequest request);

    @POST("auth/refresh")
    Call<ApiResponse<LoginResponse>> refresh(@Body com.ptithcm.movieproject.models.RefreshTokenRequest request);

    @POST("auth/logout")
    Call<ApiResponse<Void>> logout(@Body com.ptithcm.movieproject.models.RefreshTokenRequest request);
}
