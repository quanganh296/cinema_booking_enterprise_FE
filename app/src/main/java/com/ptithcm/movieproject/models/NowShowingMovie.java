package com.ptithcm.movieproject.models;

public class NowShowingMovie {
    public String title;
    public String genre;
    public String imageHint;
    public NowShowingMovie(String title, String genre, String imageHint) {
        this.title = title;
        this.genre = genre;
        this.imageHint = imageHint;
    }
}
