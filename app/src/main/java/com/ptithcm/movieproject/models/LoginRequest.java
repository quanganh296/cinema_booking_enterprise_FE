package com.ptithcm.movieproject.models;

import com.google.gson.annotations.SerializedName;

public class LoginRequest {
    @SerializedName(value = "email", alternate = {"username"})
    public String email;

    @SerializedName("password")
    public String password;

    public LoginRequest() {}

    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }
}
