package com.ptithcm.movieproject.repositories;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import androidx.lifecycle.MutableLiveData;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.ptithcm.movieproject.api.ApiClient;
import com.ptithcm.movieproject.api.MovieApi;
import com.ptithcm.movieproject.models.Movie;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.PagedResponse;
import java.lang.reflect.Type;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovieRepository {
    private static final String TAG = "MovieRepository";
    private static final String PREF_CACHE_NAME = "MovieCachePrefs";
    private static final String KEY_CACHE_PREFIX = "movies_cache_";
    
    private final MovieApi movieApi;
    private final SharedPreferences cachePrefs;
    private final Gson gson;

    public MovieRepository(Context context) {
        movieApi = ApiClient.getClient(context).create(MovieApi.class);
        cachePrefs = context.getSharedPreferences(PREF_CACHE_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public MutableLiveData<List<Movie>> getMovies(String status) {
        MutableLiveData<List<Movie>> data = new MutableLiveData<>();
        movieApi.getMovies(status, 0, 50).enqueue(new Callback<ApiResponse<PagedResponse<Movie>>>() {
            @Override
            public void onResponse(Call<ApiResponse<PagedResponse<Movie>>> call, Response<ApiResponse<PagedResponse<Movie>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<PagedResponse<Movie>> apiResponse = response.body();
                    if (apiResponse.success && apiResponse.data != null) {
                        List<Movie> list = apiResponse.data.content;
                        data.setValue(list);
                        // Save cache
                        saveToCache(status, list);
                        Log.d(TAG, "Fetched " + status + " movies from API: " + list.size());
                    } else {
                        Log.e(TAG, "Server error: " + apiResponse.message);
                        loadFromCache(status, data);
                    }
                } else {
                    Log.e(TAG, "HTTP error: " + response.code());
                    loadFromCache(status, data);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<PagedResponse<Movie>>> call, Throwable t) {
                Log.e(TAG, "Connection failure: " + t.getMessage());
                loadFromCache(status, data);
            }
        });
        return data;
    }

    public MutableLiveData<List<Movie>> searchMovies(String keyword) {
        MutableLiveData<List<Movie>> data = new MutableLiveData<>();
        movieApi.searchMovies(keyword, null, null, null, 0, 50).enqueue(new Callback<ApiResponse<PagedResponse<Movie>>>() {
            @Override
            public void onResponse(Call<ApiResponse<PagedResponse<Movie>>> call, Response<ApiResponse<PagedResponse<Movie>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<PagedResponse<Movie>> apiResponse = response.body();
                    if (apiResponse.success && apiResponse.data != null) {
                        data.setValue(apiResponse.data.content);
                    } else {
                        data.setValue(null);
                    }
                } else {
                    data.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<PagedResponse<Movie>>> call, Throwable t) {
                data.setValue(null);
            }
        });
        return data;
    }

    public MutableLiveData<Movie> getMovieById(Long id) {
        MutableLiveData<Movie> data = new MutableLiveData<>();
        movieApi.getMovieById(id).enqueue(new Callback<ApiResponse<Movie>>() {
            @Override
            public void onResponse(Call<ApiResponse<Movie>> call, Response<ApiResponse<Movie>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    data.setValue(response.body().data);
                } else {
                    data.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Movie>> call, Throwable t) {
                data.setValue(null);
            }
        });
        return data;
    }

    private void saveToCache(String status, List<Movie> list) {
        try {
            String json = gson.toJson(list);
            cachePrefs.edit().putString(KEY_CACHE_PREFIX + status, json).apply();
        } catch (Exception e) {
            Log.e(TAG, "Error saving cache", e);
        }
    }

    private void loadFromCache(String status, MutableLiveData<List<Movie>> liveData) {
        try {
            String json = cachePrefs.getString(KEY_CACHE_PREFIX + status, null);
            if (json != null) {
                Type type = new TypeToken<List<Movie>>(){}.getType();
                List<Movie> list = gson.fromJson(json, type);
                liveData.setValue(list);
                Log.d(TAG, "Loaded " + status + " movies from offline cache: " + list.size());
            } else {
                liveData.setValue(null);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading cache", e);
            liveData.setValue(null);
        }
    }
}
