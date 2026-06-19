package com.ptithcm.movieproject.models;

public class BannerSlide {
    public String subTitle;
    public String title;
    public String dateInfo;
    public int colorBg;
    public String movieTitleToBook;
    public String posterUrl;

    public BannerSlide(String subTitle, String title, String dateInfo, int colorBg, String movieTitleToBook) {
        this.subTitle = subTitle;
        this.title = title;
        this.dateInfo = dateInfo;
        this.colorBg = colorBg;
        this.movieTitleToBook = movieTitleToBook;
        this.posterUrl = null;
    }

    public BannerSlide(String subTitle, String title, String dateInfo, int colorBg, String movieTitleToBook, String posterUrl) {
        this.subTitle = subTitle;
        this.title = title;
        this.dateInfo = dateInfo;
        this.colorBg = colorBg;
        this.movieTitleToBook = movieTitleToBook;
        this.posterUrl = posterUrl;
    }
}
