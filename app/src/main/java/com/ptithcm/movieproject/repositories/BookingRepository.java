package com.ptithcm.movieproject.repositories;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.ptithcm.movieproject.api.ApiClient;
import com.ptithcm.movieproject.api.BookingApi;
import com.ptithcm.movieproject.models.BookingRequest;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.BookingResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookingRepository {
    private final BookingApi bookingApi;

    public BookingRepository(Context context) {
        bookingApi = ApiClient.getClient(context).create(BookingApi.class);
    }

    public LiveData<ApiResponse<BookingResponse>> createBooking(BookingRequest request) {
        MutableLiveData<ApiResponse<BookingResponse>> data = new MutableLiveData<>();
        bookingApi.createBooking(request).enqueue(new Callback<ApiResponse<BookingResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<BookingResponse>> call, Response<ApiResponse<BookingResponse>> response) {
                if (response.isSuccessful()) {
                    data.setValue(response.body());
                } else {
                    ApiResponse<BookingResponse> err = new ApiResponse<>();
                    err.success = false;
                    try {
                        err.message = response.errorBody() != null ? response.errorBody().string() : "Đặt vé thất bại";
                    } catch (Exception e) {
                        err.message = "Đặt vé thất bại";
                    }
                    data.setValue(err);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<BookingResponse>> call, Throwable t) {
                ApiResponse<BookingResponse> err = new ApiResponse<>();
                err.success = false;
                err.message = t.getMessage();
                data.setValue(err);
            }
        });
        return data;
    }

    public LiveData<ApiResponse<Void>> confirmBooking(Long id) {
        MutableLiveData<ApiResponse<Void>> data = new MutableLiveData<>();
        bookingApi.confirmBooking(id).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    data.setValue(response.body());
                } else {
                    ApiResponse<Void> err = new ApiResponse<>();
                    err.success = false;
                    data.setValue(err);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                ApiResponse<Void> err = new ApiResponse<>();
                err.success = false;
                data.setValue(err);
            }
        });
        return data;
    }

    public LiveData<ApiResponse<Void>> cancelBooking(Long id, Long userId) {
        MutableLiveData<ApiResponse<Void>> data = new MutableLiveData<>();
        bookingApi.cancelBooking(id, userId).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    data.setValue(response.body());
                } else {
                    ApiResponse<Void> err = new ApiResponse<>();
                    err.success = false;
                    data.setValue(err);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                ApiResponse<Void> err = new ApiResponse<>();
                err.success = false;
                data.setValue(err);
            }
        });
        return data;
    }
}
