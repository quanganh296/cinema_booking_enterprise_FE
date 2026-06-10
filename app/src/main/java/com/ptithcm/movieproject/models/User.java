package com.ptithcm.movieproject.models;

public class User {
    public long id = 1L;
    public String name;
    public String email;
    public String phone;
    public int points;
    public String rank;
    public String password;
    public String avatarUriString;

    public User(String name, String email, String phone, String password) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.points = 0; // Default loyalty points
        this.rank = "Thành viên thường";
        this.avatarUriString = null;
    }
}
