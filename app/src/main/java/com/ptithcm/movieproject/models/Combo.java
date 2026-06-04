package com.ptithcm.movieproject.models;

import com.google.gson.annotations.SerializedName;

public class Combo {
    @SerializedName("id")
    private Long id;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("price")
    private double price;

    @SerializedName("image_url")
    private String imageUrl;

    @SerializedName("category")
    private String category; // COMBO, DRINK, POPCORN, SNACK

    @SerializedName("is_active")
    private Boolean isActive;

    // Client-side quantity counter
    public int quantity = 0;

    public Combo() {}

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public String getImageUrl() { return imageUrl; }
    public String getCategory() { return category; }
    public Boolean getIsActive() { return isActive; }
}
