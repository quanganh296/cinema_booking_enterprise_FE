package com.ptithcm.movieproject.response;

import com.google.gson.annotations.SerializedName;

public class PaymentCheckStatusResponse {
    @SerializedName("status")
    private String status;

    public PaymentCheckStatusResponse() {}

    public PaymentCheckStatusResponse(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
