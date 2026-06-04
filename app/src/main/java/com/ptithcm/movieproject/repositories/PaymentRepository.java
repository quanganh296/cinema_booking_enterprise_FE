package com.ptithcm.movieproject.repositories;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.ptithcm.movieproject.api.ApiClient;
import com.ptithcm.movieproject.api.PaymentApi;
import com.ptithcm.movieproject.response.ApiResponse;
import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PaymentRepository {
    private final PaymentApi paymentApi;

    public PaymentRepository(Context context) {
        paymentApi = ApiClient.getClient(context).create(PaymentApi.class);
    }

    public LiveData<ApiResponse<String>> initiatePayment(Long bookingId) {
        MutableLiveData<ApiResponse<String>> data = new MutableLiveData<>();
        paymentApi.initiatePayment(bookingId).enqueue(new Callback<ApiResponse<String>>() {
            @Override
            public void onResponse(Call<ApiResponse<String>> call, Response<ApiResponse<String>> response) {
                if (response.isSuccessful()) {
                    data.setValue(response.body());
                } else {
                    ApiResponse<String> err = new ApiResponse<>();
                    err.success = false;
                    err.message = "Không thể khởi tạo thanh toán.";
                    data.setValue(err);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<String>> call, Throwable t) {
                ApiResponse<String> err = new ApiResponse<>();
                err.success = false;
                err.message = t.getMessage();
                data.setValue(err);
            }
        });
        return data;
    }

    public LiveData<ApiResponse<Void>> simulateWebhook(String transactionCode, String responseCode) {
        MutableLiveData<ApiResponse<Void>> data = new MutableLiveData<>();
        Map<String, String> payload = new HashMap<>();
        payload.put("transactionCode", transactionCode);
        payload.put("vnp_ResponseCode", responseCode);

        paymentApi.handleWebhook(payload).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    data.setValue(response.body());
                } else {
                    ApiResponse<Void> err = new ApiResponse<>();
                    err.success = false;
                    err.message = "Simulate webhook failed.";
                    data.setValue(err);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                ApiResponse<Void> err = new ApiResponse<>();
                err.success = false;
                err.message = t.getMessage();
                data.setValue(err);
            }
        });
        return data;
    }
}
