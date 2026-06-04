package com.ptithcm.movieproject.api;

import com.ptithcm.movieproject.models.Combo;
import com.ptithcm.movieproject.response.ApiResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ConcessionPromotionApi {
    @GET("combos")
    Call<ApiResponse<List<Combo>>> getCombos();

    @POST("combos/add-to-booking")
    Call<ApiResponse<Void>> addComboToBooking(
            @Query("bookingId") Long bookingId,
            @Query("concessionId") Long concessionId,
            @Query("quantity") int quantity
    );

    @POST("promotions/apply")
    Call<ApiResponse<Void>> applyPromotion(
            @Query("bookingId") Long bookingId,
            @Query("code") String code
    );
}
