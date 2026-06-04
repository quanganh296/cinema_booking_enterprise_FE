package com.ptithcm.movieproject.api;

import com.ptithcm.movieproject.models.ShowtimeDTO;
import com.ptithcm.movieproject.response.ApiResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ShowtimeApi {
    @GET("showtimes/by-movie")
    Call<ApiResponse<List<ShowtimeDTO>>> getShowtimesByMovie(
            @Query("movieId") Long movieId,
            @Query("date") String date
    );

    @GET("showtimes/by-cinema")
    Call<ApiResponse<List<ShowtimeDTO>>> getShowtimesByCinema(
            @Query("cinemaId") Long cinemaId,
            @Query("date") String date
    );
}
