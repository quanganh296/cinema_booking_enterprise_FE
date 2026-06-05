package com.ptithcm.movieproject.response;

public class SeatResponse {
    private Long id;
    private Long roomId;
    private String row;
    private Integer seatNumber;
    private String seatType;
    private Boolean isActive;

    public SeatResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }

    public String getRow() { return row; }
    public void setRow(String row) { this.row = row; }

    public Integer getSeatNumber() { return seatNumber; }
    public void setSeatNumber(Integer seatNumber) { this.seatNumber = seatNumber; }

    public String getSeatType() { return seatType; }
    public void setSeatType(String seatType) { this.seatType = seatType; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
