package com.ptithcm.movieproject.api;

import com.ptithcm.movieproject.response.ApiResponse;
import retrofit2.Call;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface StaffApi {
    @POST("staff/checkin")
    Call<ApiResponse<Void>> checkInTicket(
            @Query("qrCode") String qrCode,
            @Query("staffId") Long staffId
    );
}
