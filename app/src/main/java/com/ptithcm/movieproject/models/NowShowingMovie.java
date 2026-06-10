package com.ptithcm.movieproject.models;

public class NowShowingMovie {
    public String title;
    public String genre;
    public String imageHint;
    public String cardPosterImgUrl;

    public NowShowingMovie(String title, String genre, String imageHint) {
        this.title = title;
        this.genre = genre;
        this.imageHint = imageHint;
        this.cardPosterImgUrl = imageHint;
    }

    public NowShowingMovie(String title, String genre, String restriction, String synopsis, String imageHint, String cardPosterImgUrl) {
        this.title = title;
        this.genre = genre;
        this.imageHint = imageHint;
        this.cardPosterImgUrl = cardPosterImgUrl;
    }
}
