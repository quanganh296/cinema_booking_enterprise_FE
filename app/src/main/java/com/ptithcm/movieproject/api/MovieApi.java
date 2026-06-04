package com.ptithcm.movieproject.api;

import com.ptithcm.movieproject.models.Movie;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.PagedResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface MovieApi {
    @GET("movies")
    Call<ApiResponse<PagedResponse<Movie>>> getMovies(
            @Query("status") String status,
            @Query("page") Integer page,
            @Query("size") Integer size
    );

    @GET("movies/{id}")
    Call<ApiResponse<Movie>> getMovieById(@Path("id") Long id);

    @GET("movies/search")
    Call<ApiResponse<PagedResponse<Movie>>> searchMovies(
            @Query("keyword") String keyword,
            @Query("genreId") Integer genreId,
            @Query("country") String country,
            @Query("year") Integer year,
            @Query("page") Integer page,
            @Query("size") Integer size
    );
}
