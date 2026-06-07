package com.ptithcm.movieproject.models;

public class Cinema {
    public String name;
    public String address;
    public String hours;
    public String phone;
    public String accentColor;
    
    public Cinema(String name, String address, String hours, String phone, String accentColor) {
        this.name = name;
        this.address = address;
        this.hours = hours;
        this.phone = phone;
        this.accentColor = accentColor;
    }
}
