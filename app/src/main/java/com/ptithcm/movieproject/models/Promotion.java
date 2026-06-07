package com.ptithcm.movieproject.models;

public class Promotion {
    public String title;
    public String summary;
    public String details;
    public String imageResName; // Tên file hình ảnh trong res/events (ví dụ: "screen")

    public Promotion(String title, String summary, String details) {
        this.title = title;
        this.summary = summary;
        this.details = details;
    }

    public Promotion(String title, String summary, String details, String imageResName) {
        this.title = title;
        this.summary = summary;
        this.details = details;
        this.imageResName = imageResName;
    }
}
