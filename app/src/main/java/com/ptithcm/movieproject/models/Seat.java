package com.ptithcm.movieproject.models;


public class Seat {
    public enum SeatStatus { AVAILABLE, BOOKED, HELD, MAINTENANCE, SELECTED }

    private Long id;
    private String seatNumber;
    private SeatStatus status;
    private double price;

    public Long getId() { return id; }
    public String getSeatNumber() { return seatNumber; }
    public SeatStatus getStatus() { return status; }
    public void setStatus(SeatStatus status) { this.status = status; }
    public double getPrice() { return price; }
}