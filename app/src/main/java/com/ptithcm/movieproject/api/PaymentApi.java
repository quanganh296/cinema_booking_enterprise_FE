package com.ptithcm.movieproject.api;

import com.ptithcm.movieproject.response.ApiResponse;
import java.util.Map;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface PaymentApi {
    @POST("payments/initiate")
    Call<ApiResponse<String>> initiatePayment(@Query("bookingId") Long bookingId);

    @POST("payments/webhook")
    Call<ApiResponse<Void>> handleWebhook(@Body Map<String, String> payload);
}
