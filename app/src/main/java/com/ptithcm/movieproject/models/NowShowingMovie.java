package com.ptithcm.movieproject.models;

public class NowShowingMovie {
    public String title;
    public String genre;
    public String imageHint;
    public String cardPosterImgUrl;
    public int duration = 120;

    private String formatTitle(String originalTitle, String mGenre) {
        if (mGenre != null && (mGenre.toLowerCase().contains("kinh dị") || mGenre.toLowerCase().contains("horror") || mGenre.toLowerCase().contains("kinh di"))) {
            if (originalTitle != null && !originalTitle.startsWith("[16+]")) {
                return "[16+] " + originalTitle;
            }
        }
        return originalTitle;
    }

    public NowShowingMovie(String title, String genre, String imageHint) {
        this.genre = genre;
        this.title = formatTitle(title, genre);
        this.imageHint = imageHint;
        this.cardPosterImgUrl = imageHint;
    }

    public NowShowingMovie(String title, String genre, String restriction, String synopsis, String imageHint, String cardPosterImgUrl) {
        this.genre = genre;
        this.title = formatTitle(title, genre);
        this.imageHint = imageHint;
        this.cardPosterImgUrl = cardPosterImgUrl;
    }

    public NowShowingMovie(String title, String genre, String imageHint, int duration) {
        this.genre = genre;
        this.title = formatTitle(title, genre);
        this.imageHint = imageHint;
        this.cardPosterImgUrl = imageHint;
        this.duration = duration;
    }
}
