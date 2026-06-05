package com.ptithcm.movieproject.response;

public class ReviewResponse {
    private Long id;
    private Long userId;
    private Long movieId;
    private Integer rating;
    private String comment;
    private Boolean isSpoiler;
    private String createdAt;

    public ReviewResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public Boolean getIsSpoiler() { return isSpoiler; }
    public void setIsSpoiler(Boolean isSpoiler) { this.isSpoiler = isSpoiler; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
