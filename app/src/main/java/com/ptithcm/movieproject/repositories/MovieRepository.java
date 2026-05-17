package com.ptithcm.movieproject.repositories;


import android.content.Context;
import androidx.lifecycle.MutableLiveData;
import com.ptithcm.movieproject.api.ApiClient;
import com.ptithcm.movieproject.api.MovieApi;
import com.ptithcm.movieproject.models.Movie;
import com.ptithcm.movieproject.response.ApiResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovieRepository {
    private MovieApi movieApi;

    public MovieRepository(Context context) {
        movieApi = ApiClient.getClient(context).create(MovieApi.class);
    }

    public MutableLiveData<List<Movie>> getMovies() {
        MutableLiveData<List<Movie>> data = new MutableLiveData<>();
        movieApi.getAllMovies().enqueue(new Callback<ApiResponse<List<Movie>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Movie>>> call, Response<ApiResponse<List<Movie>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    data.setValue(response.body().getData());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Movie>>> call, Throwable t) {
                data.setValue(null);
            }
        });
        return data;
    }
}