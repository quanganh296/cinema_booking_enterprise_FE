package com.ptithcm.movieproject.models;

public class Movie {

    private String name;
    private String image;
    private double rating;

    public Movie(String name, String image, double rating) {
        this.name = name;
        this.image = image;
        this.rating = rating;
    }

    public String getName() {
        return name;
    }

    public String getImage() {
        return image;
    }

    public double getRating() {
        return rating;
    }
}