package com.ptithcm.movieproject.response;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {
    @SerializedName(value = "accessToken", alternate = {"access_token", "token"})
    public String accessToken;

    @SerializedName(value = "refreshToken", alternate = {"refresh_token"})
    public String refreshToken;

    @SerializedName(value = "user", alternate = {"user_info", "data"})
    public UserResponse user;

    public LoginResponse() {}

    public String getAccessToken() {
        return accessToken;
    }
}
