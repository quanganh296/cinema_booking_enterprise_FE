package com.ptithcm.movieproject.repositories;

import com.ptithcm.movieproject.api.ApiClient;
import com.ptithcm.movieproject.api.MovieBookingApi;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.CinemaResponse;

import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CinemaRepository {

    private final MovieBookingApi api;

    public CinemaRepository() {
        this.api = ApiClient.getInstance().getApi();
    }

    public void getAllCinemas(RepositoryCallback<List<CinemaResponse>> callback) {
        api.getAllCinemas().enqueue(new Callback<ApiResponse<List<CinemaResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<CinemaResponse>>> call, Response<ApiResponse<List<CinemaResponse>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<CinemaResponse>> body = response.body();
                    if (body.isSuccess()) {
                        callback.onSuccess(body.getData());
                    } else {
                        callback.onError(body.getMessage());
                    }
                } else {
                    callback.onError("Không thể tải danh sách rạp (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<CinemaResponse>>> call, Throwable t) {
                callback.onError(t.getLocalizedMessage());
            }
        });
    }

    public void getCinemaById(Long id, RepositoryCallback<CinemaResponse> callback) {
        api.getCinemaById(id).enqueue(new Callback<ApiResponse<CinemaResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<CinemaResponse>> call, Response<ApiResponse<CinemaResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<CinemaResponse> body = response.body();
                    if (body.isSuccess()) {
                        callback.onSuccess(body.getData());
                    } else {
                        callback.onError(body.getMessage());
                    }
                } else {
                    callback.onError("Không thể tải thông tin rạp (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<CinemaResponse>> call, Throwable t) {
                callback.onError(t.getLocalizedMessage());
            }
        });
    }

    public void getCinemasByCity(String city, RepositoryCallback<List<CinemaResponse>> callback) {
        api.getCinemasByCity(city).enqueue(new Callback<ApiResponse<List<CinemaResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<CinemaResponse>>> call, Response<ApiResponse<List<CinemaResponse>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<CinemaResponse>> body = response.body();
                    if (body.isSuccess()) {
                        callback.onSuccess(body.getData());
                    } else {
                        callback.onError(body.getMessage());
                    }
                } else {
                    callback.onError("Không thể tìm rạp theo thành phố (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<CinemaResponse>>> call, Throwable t) {
                callback.onError(t.getLocalizedMessage());
            }
        });
    }

    public void getShowtimesByCinema(Long cinemaId, String date, RepositoryCallback<List<Object>> callback) {
        api.getShowtimesByCinema(cinemaId, date).enqueue(new Callback<ApiResponse<List<Object>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Object>>> call, Response<ApiResponse<List<Object>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<Object>> body = response.body();
                    if (body.isSuccess()) {
                        callback.onSuccess(body.getData());
                    } else {
                        callback.onError(body.getMessage());
                    }
                } else {
                    callback.onError("Không thể tải lịch chiếu rạp (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Object>>> call, Throwable t) {
                callback.onError(t.getLocalizedMessage());
            }
        });
    }
}
