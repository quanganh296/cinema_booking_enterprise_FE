package com.ptithcm.movieproject.response;

import com.google.gson.annotations.SerializedName;

public class QRGenerationResponse {
    @SerializedName("qr_image_url")
    private String qrImageUrl;

    @SerializedName("payment_code")
    private String paymentCode;

    public QRGenerationResponse() {}

    public QRGenerationResponse(String qrImageUrl, String paymentCode) {
        this.qrImageUrl = qrImageUrl;
        this.paymentCode = paymentCode;
    }

    public String getQrImageUrl() {
        return qrImageUrl;
    }

    public void setQrImageUrl(String qrImageUrl) {
        this.qrImageUrl = qrImageUrl;
    }

    public String getPaymentCode() {
        return paymentCode;
    }

    public void setPaymentCode(String paymentCode) {
        this.paymentCode = paymentCode;
    }
}
