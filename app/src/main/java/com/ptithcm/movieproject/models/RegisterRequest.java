package com.ptithcm.movieproject.models;

import com.google.gson.annotations.SerializedName;

public class RegisterRequest {
    @SerializedName(value = "full_name", alternate = {"full_name"})
    public String fullName;

    @SerializedName("email")
    public String email;

    @SerializedName("password")
    public String password;

    @SerializedName("phone")
    public String phone;

    public RegisterRequest() {}

    public RegisterRequest(String fullName, String email, String phone, String password) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.password = password;
    }
}
