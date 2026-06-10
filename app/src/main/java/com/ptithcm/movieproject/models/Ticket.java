package com.ptithcm.movieproject.models;

public class Ticket {
    public String userEmail;
    public String movieTitle;
    public String showtime;
    public String seats;
    public String orderCode;
    public boolean isPaid;
    public double subtotalTicket;
    public double subtotalFood;
    public double discount;
    public double total;
    public String bookingDate;
    public long bookingTimestamp = System.currentTimeMillis();
    public boolean synced = false;

    public Ticket(String userEmail, String movieTitle, String showtime, String seats, String orderCode, boolean isPaid,
                  double subtotalTicket, double subtotalFood, double discount, double total, String bookingDate) {
        this.userEmail = userEmail;
        this.movieTitle = movieTitle;
        this.showtime = showtime;
        this.seats = seats;
        this.orderCode = orderCode;
        this.isPaid = isPaid;
        this.subtotalTicket = subtotalTicket;
        this.subtotalFood = subtotalFood;
        this.discount = discount;
        this.total = total;
        this.bookingDate = bookingDate;
        this.bookingTimestamp = System.currentTimeMillis();
        this.synced = false;
    }

    public Ticket(String userEmail, String movieTitle, String showtime, String seats, String orderCode, boolean isPaid,
                  double subtotalTicket, double subtotalFood, double discount, double total, String bookingDate, long bookingTimestamp) {
        this(userEmail, movieTitle, showtime, seats, orderCode, isPaid, subtotalTicket, subtotalFood, discount, total, bookingDate);
        this.bookingTimestamp = bookingTimestamp;
    }

    public Ticket(String userEmail, String movieTitle, String showtime, String seats, String orderCode, boolean isPaid,
                  double subtotalTicket, double subtotalFood, double discount, double total, String bookingDate, long bookingTimestamp, boolean synced) {
        this(userEmail, movieTitle, showtime, seats, orderCode, isPaid, subtotalTicket, subtotalFood, discount, total, bookingDate, bookingTimestamp);
        this.synced = synced;
    }
}
