package com.ptithcm.movieproject.models;

import com.google.gson.annotations.SerializedName;

public class Cinema {
    @SerializedName("id")
    private Long id;

    @SerializedName("name")
    private String name;

    @SerializedName("address")
    private String address;

    @SerializedName("city")
    private String city;

    @SerializedName("phone")
    private String phone;

    @SerializedName("parking_info")
    private String parkingInfo;

    @SerializedName("latitude")
    private Double latitude;

    @SerializedName("longitude")
    private Double longitude;

    @SerializedName("is_active")
    private Boolean isActive;

    @SerializedName("room_count")
    private Integer roomCount;

    public Cinema() {}

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public String getPhone() { return phone; }
    public String getParkingInfo() { return parkingInfo; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public Boolean getIsActive() { return isActive; }
    public Integer getRoomCount() { return roomCount; }
}
