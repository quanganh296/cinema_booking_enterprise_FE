package com.ptithcm.movieproject.response;

import com.google.gson.annotations.SerializedName;

public class ApiResponse<T> {
    @SerializedName(value = "success", alternate = {"status"})
    public boolean success;

    @SerializedName(value = "message", alternate = {"msg"})
    public String message;

    @SerializedName(value = "data", alternate = {"result", "content"})
    public T data;

    @SerializedName("timestamp")
    public String timestamp;

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public T getData() { return data; }
}
