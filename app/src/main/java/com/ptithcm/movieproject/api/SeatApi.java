package com.ptithcm.movieproject.api;

import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.ShowtimeSeatResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface SeatApi {
    @GET("seats/showtime/{showtimeId}")
    Call<ApiResponse<List<ShowtimeSeatResponse>>> getSeatsByShowtime(@Path("showtimeId") Long showtimeId);
}
