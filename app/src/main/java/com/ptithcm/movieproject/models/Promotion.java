package com.ptithcm.movieproject.models;

public class Promotion {
    public String title;
    public String summary;
    public String details;
    public String imageResName;

    public Promotion(String title, String summary, String details) {
        this.title = title;
        this.summary = summary;
        this.details = details;
        this.imageResName = "ic_gift";
    }

    public Promotion(String title, String summary, String details, String imageResName) {
        this.title = title;
        this.summary = summary;
        this.details = details;
        this.imageResName = imageResName;
    }
}
