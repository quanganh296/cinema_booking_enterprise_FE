package com.ptithcm.movieproject.response;

import com.google.gson.annotations.SerializedName;

public class ShowtimeSeatResponse {
    @SerializedName("id")
    public Long id;

    @SerializedName("showtime_id")
    public Long showtimeId;

    @SerializedName("seat_id")
    public Long seatId;

    @SerializedName("status")
    public String status; // AVAILABLE, BOOKED, HOLD, UNAVAILABLE

    @SerializedName("price")
    public double price;

    @SerializedName("booked_at")
    public String bookedAt;

    // Local client-side helper fields
    public String seatName;
    public boolean isSelected = false;

    public ShowtimeSeatResponse() {}
}
