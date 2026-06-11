package com.ptithcm.movieproject.models;

public class ComingSoonMovie {
    public String title;
    public String releaseDate;
    public String genre;
    public String synopsis;
    public String cardPosterImgUrl;
    public int duration = 120;

    public ComingSoonMovie(String title, String releaseDate, String genre, String synopsis) {
        this.title = title;
        this.releaseDate = releaseDate;
        this.genre = genre;
        this.synopsis = synopsis;
        this.cardPosterImgUrl = "";
    }

    public ComingSoonMovie(String title, String releaseDate, String genre, String synopsis, String cardPosterImgUrl) {
        this.title = title;
        this.releaseDate = releaseDate;
        this.genre = genre;
        this.synopsis = synopsis;
        this.cardPosterImgUrl = cardPosterImgUrl;
    }

    public ComingSoonMovie(String title, String releaseDate, String genre, String synopsis, String cardPosterImgUrl, int duration) {
        this.title = title;
        this.releaseDate = releaseDate;
        this.genre = genre;
        this.synopsis = synopsis;
        this.cardPosterImgUrl = cardPosterImgUrl;
        this.duration = duration;
    }
}
