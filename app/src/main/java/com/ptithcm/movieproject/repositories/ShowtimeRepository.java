package com.ptithcm.movieproject.repositories;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.ptithcm.movieproject.api.ApiClient;
import com.ptithcm.movieproject.api.ShowtimeApi;
import com.ptithcm.movieproject.models.ShowtimeDTO;
import com.ptithcm.movieproject.response.ApiResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ShowtimeRepository {
    private final ShowtimeApi showtimeApi;

    public ShowtimeRepository(Context context) {
        showtimeApi = ApiClient.getClient(context).create(ShowtimeApi.class);
    }

    public LiveData<List<ShowtimeDTO>> getShowtimesByMovie(Long movieId, String date) {
        MutableLiveData<List<ShowtimeDTO>> data = new MutableLiveData<>();
        showtimeApi.getShowtimesByMovie(movieId, date).enqueue(new Callback<ApiResponse<List<ShowtimeDTO>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<ShowtimeDTO>>> call, Response<ApiResponse<List<ShowtimeDTO>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<ShowtimeDTO>> apiResponse = response.body();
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
            public void onFailure(Call<ApiResponse<List<ShowtimeDTO>>> call, Throwable t) {
                data.setValue(null);
            }
        });
        return data;
    }

    public LiveData<List<ShowtimeDTO>> getShowtimesByCinema(Long cinemaId, String date) {
        MutableLiveData<List<ShowtimeDTO>> data = new MutableLiveData<>();
        showtimeApi.getShowtimesByCinema(cinemaId, date).enqueue(new Callback<ApiResponse<List<ShowtimeDTO>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<ShowtimeDTO>>> call, Response<ApiResponse<List<ShowtimeDTO>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<ShowtimeDTO>> apiResponse = response.body();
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
            public void onFailure(Call<ApiResponse<List<ShowtimeDTO>>> call, Throwable t) {
                data.setValue(null);
            }
        });
        return data;
    }
}
