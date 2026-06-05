package com.ptithcm.movieproject.models;

public class ReviewRequest {
    private Long userId;
    private Long movieId;
    private Integer rating;
    private String comment;
    private Boolean isSpoiler;

    public ReviewRequest() {}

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
}
