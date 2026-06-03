package com.ptithcm.movieproject.repositories;

import android.content.Context;
import android.util.Log;
import androidx.lifecycle.MutableLiveData;
import com.ptithcm.movieproject.api.ApiClient;
import com.ptithcm.movieproject.api.MovieApi;
import com.ptithcm.movieproject.models.Movie;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.PagedResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovieRepository {
    private static final String TAG = "MovieRepository";
    private MovieApi movieApi;

    public MovieRepository(Context context) {
        movieApi = ApiClient.getClient(context).create(MovieApi.class);
    }

    public MutableLiveData<List<Movie>> getMovies() {
        MutableLiveData<List<Movie>> data = new MutableLiveData<>();
        movieApi.getAllMovies().enqueue(new Callback<ApiResponse<PagedResponse<Movie>>>() {
            @Override
            public void onResponse(Call<ApiResponse<PagedResponse<Movie>>> call, Response<ApiResponse<PagedResponse<Movie>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<PagedResponse<Movie>> apiResponse = response.body();
                    if (apiResponse.success && apiResponse.data != null) {
                        // Lấy danh sách phim từ trong đối tượng content của PagedResponse
                        data.setValue(apiResponse.data.content);
                        Log.d(TAG, "Lấy danh sách phim thành công: " + apiResponse.data.content.size());
                    } else {
                        Log.e(TAG, "Lỗi từ server: " + apiResponse.message);
                        data.setValue(null);
                    }
                } else {
                    Log.e(TAG, "Lỗi HTTP: " + response.code());
                    data.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<PagedResponse<Movie>>> call, Throwable t) {
                Log.e(TAG, "Lỗi kết nối API: " + t.getMessage());
                data.setValue(null);
            }
        });
        return data;
    }
}
