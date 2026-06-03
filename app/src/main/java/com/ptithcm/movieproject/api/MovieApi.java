package com.ptithcm.movieproject.api;

import com.ptithcm.movieproject.models.Movie;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.PagedResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface MovieApi {
    @GET("movies")
    Call<ApiResponse<PagedResponse<Movie>>> getAllMovies();

    @GET("movies/{id}")
    Call<ApiResponse<Movie>> getMovieById(@Path("id") Long id);

    @GET("movies/search")
    Call<ApiResponse<PagedResponse<Movie>>> searchMovies(@Query("keyword") String keyword);
}
