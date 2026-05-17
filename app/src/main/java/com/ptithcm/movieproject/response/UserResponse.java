package com.ptithcm.movieproject.response;

import com.google.gson.annotations.SerializedName;

public class UserResponse {
    @SerializedName("id")
    public Long id;

    @SerializedName(value = "email", alternate = {"username"})
    public String email;
    
    @SerializedName(value = "full_name", alternate = {"fullName"})
    public String fullName;
    
    @SerializedName("phone")
    public String phone;
    
    @SerializedName(value = "avatar_url", alternate = {"avatarUrl"})
    public String avatarUrl;

    @SerializedName(value = "role_id", alternate = {"roleId"})
    public Integer roleId;

    public UserResponse() {}
}
