package com.ptithcm.movieproject.models;

public class ComingSoonMovie {
    public String title;
    public String releaseDate;
    public String genre;
    public String synopsis;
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

    public ComingSoonMovie(String title, String releaseDate, String genre, String synopsis) {
        this.genre = genre;
        this.title = formatTitle(title, genre);
        this.releaseDate = releaseDate;
        this.synopsis = synopsis;
        this.cardPosterImgUrl = "";
    }

    public ComingSoonMovie(String title, String releaseDate, String genre, String synopsis, String cardPosterImgUrl) {
        this.genre = genre;
        this.title = formatTitle(title, genre);
        this.releaseDate = releaseDate;
        this.synopsis = synopsis;
        this.cardPosterImgUrl = cardPosterImgUrl;
    }

    public ComingSoonMovie(String title, String releaseDate, String genre, String synopsis, String cardPosterImgUrl, int duration) {
        this.genre = genre;
        this.title = formatTitle(title, genre);
        this.releaseDate = releaseDate;
        this.synopsis = synopsis;
        this.cardPosterImgUrl = cardPosterImgUrl;
        this.duration = duration;
    }
}
