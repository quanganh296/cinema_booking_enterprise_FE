package com.ptithcm.movieproject.models;

public class Movie {
    private String id;
    private String title;
    private String genre;
    private String duration;
    private double rating;
    private String posterUrl;

    public Movie(String id, String title, String genre, String duration, double rating, String posterUrl) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.duration = duration;
        this.rating = rating;
        this.posterUrl = posterUrl;
    }

    // Getters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public String getDuration() { return duration; }
    public double getRating() { return rating; }
    public String getPosterUrl() { return posterUrl; }
}
