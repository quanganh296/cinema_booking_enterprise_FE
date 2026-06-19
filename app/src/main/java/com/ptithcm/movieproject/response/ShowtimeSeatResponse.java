package com.ptithcm.movieproject.response;

import com.google.gson.annotations.SerializedName;

public class ShowtimeSeatResponse {
    private Long id;

    @SerializedName("showtime_id")
    private Long showtimeId;

    @SerializedName("seat_id")
    private Long seatId;

    @SerializedName("seat_row")
    private String row;

    @SerializedName("seat_number")
    private Integer seatNumber;

    @SerializedName("seat_code")
    private String seatName;

    @SerializedName("seat_type_id")
    private Long seatTypeId;

    @SerializedName("seat_type_name")
    private String seatTypeName;

    private String status;

    private Double price;

    @SerializedName("booked_at")
    private String bookedAt;

    public ShowtimeSeatResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getShowtimeId() { return showtimeId; }
    public void setShowtimeId(Long showtimeId) { this.showtimeId = showtimeId; }

    public Long getSeatId() { return seatId; }
    public void setSeatId(Long seatId) { this.seatId = seatId; }

    public String getRow() { return row; }
    public void setRow(String row) { this.row = row; }

    public Integer getSeatNumber() { return seatNumber; }
    public void setSeatNumber(Integer seatNumber) { this.seatNumber = seatNumber; }

    public String getSeatName() { return seatName; }
    public void setSeatName(String seatName) { this.seatName = seatName; }

    public Long getSeatTypeId() { return seatTypeId; }
    public void setSeatTypeId(Long seatTypeId) { this.seatTypeId = seatTypeId; }

    public String getSeatTypeName() { return seatTypeName; }
    public void setSeatTypeName(String seatTypeName) { this.seatTypeName = seatTypeName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getBookedAt() { return bookedAt; }
    public void setBookedAt(String bookedAt) { this.bookedAt = bookedAt; }
}
