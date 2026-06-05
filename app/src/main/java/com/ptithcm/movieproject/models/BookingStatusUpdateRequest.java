package com.ptithcm.movieproject.models;

public class BookingStatusUpdateRequest {
    private String status; // "PENDING", "CONFIRMED", "PAID", "CANCELLED", "EXPIRED"

    public BookingStatusUpdateRequest() {}

    public BookingStatusUpdateRequest(String status) {
        this.status = status;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
