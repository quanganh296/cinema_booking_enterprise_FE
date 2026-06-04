package com.ptithcm.movieproject.models;

import com.google.gson.annotations.SerializedName;

public class ShowtimeDTO {
    @SerializedName("id")
    public Long id;
    
    @SerializedName("start_time")
    public String startTime;
    
    @SerializedName("end_time")
    public String endTime;
    
    @SerializedName("base_price")
    public double basePrice;
    
    @SerializedName("status")
    public String status;

    // From by-movie query
    @SerializedName("room_id")
    public Long roomId;
    
    @SerializedName("room_name")
    public String roomName;
    
    @SerializedName("room_type")
    public String roomType;
    
    @SerializedName("cinema_id")
    public Long cinemaId;
    
    @SerializedName("cinema_name")
    public String cinemaName;
    
    @SerializedName("cinema_address")
    public String cinemaAddress;

    // From by-cinema query
    @SerializedName("movie_id")
    public Long movieId;
    
    @SerializedName("movie_title")
    public String movieTitle;
    
    @SerializedName("movie_poster_url")
    public String moviePosterUrl;
}
