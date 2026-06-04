package com.ptithcm.movieproject.response;

import com.google.gson.annotations.SerializedName;

public class BookingResponse {
    @SerializedName("id")
    public Long id;

    @SerializedName("booking_code")
    public String bookingCode;

    @SerializedName("user_id")
    public Long userId;

    @SerializedName("showtime_id")
    public Long showtimeId;

    @SerializedName("subtotal_ticket")
    public double subtotalTicket;

    @SerializedName("subtotal_food")
    public double subtotalFood;

    @SerializedName("discount_amount")
    public double discountAmount;

    @SerializedName("final_amount")
    public double finalAmount;

    @SerializedName("status")
    public String status;

    @SerializedName("expires_at")
    public String expiresAt;

    @SerializedName("created_at")
    public String createdAt;

    public BookingResponse() {}
}
