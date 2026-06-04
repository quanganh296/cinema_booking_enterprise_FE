package com.ptithcm.movieproject.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class BookingRequest {
    @SerializedName("user_id")
    private Long userId;

    @SerializedName("showtime_id")
    private Long showtimeId;

    @SerializedName("seat_ids")
    private List<Long> seatIds;

    public BookingRequest(Long userId, Long showtimeId, List<Long> seatIds) {
        this.userId = userId;
        this.showtimeId = showtimeId;
        this.seatIds = seatIds;
    }

    public Long getUserId() { return userId; }
    public Long getShowtimeId() { return showtimeId; }
    public List<Long> getSeatIds() { return seatIds; }
}
