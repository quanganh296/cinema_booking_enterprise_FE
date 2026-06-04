package com.ptithcm.movieproject.repositories;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.ptithcm.movieproject.api.ApiClient;
import com.ptithcm.movieproject.api.SeatApi;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.ShowtimeSeatResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SeatRepository {
    private final SeatApi seatApi;

    public SeatRepository(Context context) {
        seatApi = ApiClient.getClient(context).create(SeatApi.class);
    }

    public LiveData<List<ShowtimeSeatResponse>> getSeatsByShowtime(Long showtimeId) {
        MutableLiveData<List<ShowtimeSeatResponse>> data = new MutableLiveData<>();
        seatApi.getSeatsByShowtime(showtimeId).enqueue(new Callback<ApiResponse<List<ShowtimeSeatResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<ShowtimeSeatResponse>>> call, Response<ApiResponse<List<ShowtimeSeatResponse>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<ShowtimeSeatResponse>> apiResponse = response.body();
                    if (apiResponse.success && apiResponse.data != null) {
                        data.setValue(apiResponse.data);
                    } else {
                        data.setValue(null);
                    }
                } else {
                    data.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<ShowtimeSeatResponse>>> call, Throwable t) {
                data.setValue(null);
            }
        });
        return data;
    }
}
