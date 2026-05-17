package com.ptithcm.movieproject.models;

import java.util.Arrays;
import java.util.List;

public class Movie {
    private String id;
    private String title;
    private String description;
    private String posterUrl;
    private String duration;
    private String releaseDate;
    private double rating;
    private List<String> genres;
    private List<String> actors;

    public Movie() {}

    public Movie(String id, String title, String description, String duration, double rating, String posterUrl) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.duration = duration;
        this.rating = rating;
        this.posterUrl = posterUrl;
        this.genres = Arrays.asList(description.split(", "));
    }

    // Getters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getPosterUrl() { return posterUrl; }
    public String getDuration() { return duration; }
    public double getRating() { return rating; }
    public List<String> getGenres() { return genres; }
}