package com.ptithcm.movieproject.api;

import com.ptithcm.movieproject.models.BookingRequest;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.BookingResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface BookingApi {
    @POST("bookings")
    Call<ApiResponse<BookingResponse>> createBooking(@Body BookingRequest request);

    @PUT("bookings/{id}/confirm")
    Call<ApiResponse<Void>> confirmBooking(@Path("id") Long id);

    @PUT("bookings/{id}/cancel")
    Call<ApiResponse<Void>> cancelBooking(@Path("id") Long id, @Query("userId") Long userId);
}
