package com.ptithcm.movieproject.repositories;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.ptithcm.movieproject.api.ApiClient;
import com.ptithcm.movieproject.api.ConcessionPromotionApi;
import com.ptithcm.movieproject.models.Combo;
import com.ptithcm.movieproject.response.ApiResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ConcessionPromotionRepository {
    private final ConcessionPromotionApi api;

    public ConcessionPromotionRepository(Context context) {
        api = ApiClient.getClient(context).create(ConcessionPromotionApi.class);
    }

    public LiveData<List<Combo>> getCombos() {
        MutableLiveData<List<Combo>> data = new MutableLiveData<>();
        api.getCombos().enqueue(new Callback<ApiResponse<List<Combo>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Combo>>> call, Response<ApiResponse<List<Combo>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    data.setValue(response.body().data);
                } else {
                    data.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Combo>>> call, Throwable t) {
                data.setValue(null);
            }
        });
        return data;
    }

    public LiveData<ApiResponse<Void>> addComboToBooking(Long bookingId, Long concessionId, int quantity) {
        MutableLiveData<ApiResponse<Void>> data = new MutableLiveData<>();
        api.addComboToBooking(bookingId, concessionId, quantity).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    data.setValue(response.body());
                } else {
                    ApiResponse<Void> err = new ApiResponse<>();
                    err.success = false;
                    try {
                        err.message = response.errorBody() != null ? response.errorBody().string() : "Thêm combo thất bại";
                    } catch (Exception e) {
                        err.message = "Thêm combo thất bại";
                    }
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

    public LiveData<ApiResponse<Void>> applyPromotion(Long bookingId, String code) {
        MutableLiveData<ApiResponse<Void>> data = new MutableLiveData<>();
        api.applyPromotion(bookingId, code).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    data.setValue(response.body());
                } else {
                    ApiResponse<Void> err = new ApiResponse<>();
                    err.success = false;
                    try {
                        err.message = response.errorBody() != null ? response.errorBody().string() : "Áp mã giảm giá thất bại";
                    } catch (Exception e) {
                        err.message = "Áp mã giảm giá thất bại";
                    }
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
