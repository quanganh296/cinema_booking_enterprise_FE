package com.ptithcm.movieproject.api;

import com.ptithcm.movieproject.models.Cinema;
import com.ptithcm.movieproject.response.ApiResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface CinemaApi {
    @GET("cinemas")
    Call<ApiResponse<List<Cinema>>> getCinemas();

    @GET("cinemas/{id}")
    Call<ApiResponse<Cinema>> getCinemaById(@Path("id") Long id);

    @GET("cinemas/city/{city}")
    Call<ApiResponse<List<Cinema>>> getCinemasByCity(@Path("city") String city);
}
