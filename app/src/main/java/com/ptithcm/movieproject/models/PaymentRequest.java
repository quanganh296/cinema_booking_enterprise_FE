package com.ptithcm.movieproject.models;

public class PaymentRequest {
    private Long bookingId;
    private String provider; // "MOMO", "ZALOPAY", "VNPAY", "STRIPE", "CASH"
    private String transactionCode;
    private Double amount;
    private String status; // "PENDING", "SUCCESS", "FAILED", "REFUNDED"
    private String paidAt; // date-time
    private String rawResponse;

    public PaymentRequest() {}

    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }

    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }

    public String getTransactionCode() { return transactionCode; }
    public void setTransactionCode(String transactionCode) { this.transactionCode = transactionCode; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaidAt() { return paidAt; }
    public void setPaidAt(String paidAt) { this.paidAt = paidAt; }

    public String getRawResponse() { return rawResponse; }
    public void setRawResponse(String rawResponse) { this.rawResponse = rawResponse; }
}
