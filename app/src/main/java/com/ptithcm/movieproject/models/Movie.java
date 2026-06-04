package com.ptithcm.movieproject.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Movie {
    @SerializedName("id")
    public Long id;

    @SerializedName("title")
    public String title;

    @SerializedName("description")
    public String description;

    @SerializedName("poster_url")
    public String posterUrl;

    @SerializedName("duration_minutes")
    public Integer duration;

    @SerializedName("release_date")
    public String releaseDate;

    @SerializedName("genre_names")
    public List<String> genres;

    @SerializedName("trailer_url")
    public String trailerUrl;

    @SerializedName("banner_url")
    public String bannerUrl;

    public Movie() {}

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getPosterUrl() { return posterUrl; }
    public List<String> getGenres() { return genres; }
    public String getTrailerUrl() { return trailerUrl; }
    public String getBannerUrl() { return bannerUrl; }
}
