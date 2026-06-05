package com.ptithcm.movieproject.response;

public class PriceConfigResponse {
    private Integer id;
    private String dayType; // "WEEKDAY", "WEEKEND", "HOLIDAY"
    private String timeSlot; // "MORNING", "AFTERNOON", "EVENING", "NIGHT"
    private Long seatTypeId;
    private String hallType; // "TWO_D", "THREE_D", "IMAX", "FOUR_DX", "GOLD_CLASS"
    private Double surchargeAmount;

    public PriceConfigResponse() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getDayType() { return dayType; }
    public void setDayType(String dayType) { this.dayType = dayType; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public Long getSeatTypeId() { return seatTypeId; }
    public void setSeatTypeId(Long seatTypeId) { this.seatTypeId = seatTypeId; }

    public String getHallType() { return hallType; }
    public void setHallType(String hallType) { this.hallType = hallType; }

    public Double getSurchargeAmount() { return surchargeAmount; }
    public void setSurchargeAmount(Double surchargeAmount) { this.surchargeAmount = surchargeAmount; }
}
