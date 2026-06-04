package com.ptithcm.movieproject.repositories;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.ptithcm.movieproject.api.ApiClient;
import com.ptithcm.movieproject.api.StaffApi;
import com.ptithcm.movieproject.response.ApiResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StaffRepository {
    private final StaffApi staffApi;

    public StaffRepository(Context context) {
        staffApi = ApiClient.getClient(context).create(StaffApi.class);
    }

    public LiveData<ApiResponse<Void>> checkInTicket(String qrCode, Long staffId) {
        MutableLiveData<ApiResponse<Void>> data = new MutableLiveData<>();
        staffApi.checkInTicket(qrCode, staffId).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    data.setValue(response.body());
                } else {
                    ApiResponse<Void> err = new ApiResponse<>();
                    err.success = false;
                    try {
                        String rawError = response.errorBody() != null ? response.errorBody().string() : "";
                        if (rawError.contains("AlreadyCheckedInException") || rawError.contains("already checked in")) {
                            err.message = "Vé này đã được check-in trước đó!";
                        } else if (rawError.contains("Ticket not found")) {
                            err.message = "Không tìm thấy vé hợp lệ!";
                        } else {
                            err.message = "Check-in thất bại: " + (rawError.isEmpty() ? "Lỗi hệ thống" : rawError);
                        }
                    } catch (Exception e) {
                        err.message = "Check-in thất bại";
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
