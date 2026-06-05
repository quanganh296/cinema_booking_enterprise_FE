package com.ptithcm.movieproject.models;

public class ShowtimeCreateRequest {
    private Long movieId;
    private Long roomId;
    private String startTime; // date-time, e.g., "YYYY-MM-DDTHH:mm:ss"
    private Double basePrice;

    public ShowtimeCreateRequest() {}

    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }

    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public Double getBasePrice() { return basePrice; }
    public void setBasePrice(Double basePrice) { this.basePrice = basePrice; }
}
