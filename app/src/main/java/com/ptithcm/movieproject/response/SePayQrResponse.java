package com.ptithcm.movieproject.response;

public class SePayQrResponse {
    private String qrUrl;
    private String orderCode;
    private double amount;

    public SePayQrResponse() {}

    public String getQrUrl() { return qrUrl; }
    public void setQrUrl(String qrUrl) { this.qrUrl = qrUrl; }

    public String getOrderCode() { return orderCode; }
    public void setOrderCode(String orderCode) { this.orderCode = orderCode; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
}
