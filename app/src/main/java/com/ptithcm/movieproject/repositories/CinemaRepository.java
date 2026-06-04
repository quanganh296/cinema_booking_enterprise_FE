package com.ptithcm.movieproject.repositories;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import androidx.lifecycle.MutableLiveData;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.ptithcm.movieproject.api.ApiClient;
import com.ptithcm.movieproject.api.CinemaApi;
import com.ptithcm.movieproject.models.Cinema;
import com.ptithcm.movieproject.response.ApiResponse;
import java.lang.reflect.Type;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CinemaRepository {
    private static final String TAG = "CinemaRepository";
    private static final String PREF_CACHE_NAME = "CinemaCachePrefs";
    private static final String KEY_CACHE_ALL = "cinemas_all";
    private static final String KEY_CACHE_CITY_PREFIX = "cinemas_city_";

    private final CinemaApi cinemaApi;
    private final SharedPreferences cachePrefs;
    private final Gson gson;

    public CinemaRepository(Context context) {
        cinemaApi = ApiClient.getClient(context).create(CinemaApi.class);
        cachePrefs = context.getSharedPreferences(PREF_CACHE_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public MutableLiveData<List<Cinema>> getCinemas() {
        MutableLiveData<List<Cinema>> data = new MutableLiveData<>();
        cinemaApi.getCinemas().enqueue(new Callback<ApiResponse<List<Cinema>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Cinema>>> call, Response<ApiResponse<List<Cinema>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<Cinema>> apiResponse = response.body();
                    if (apiResponse.success && apiResponse.data != null) {
                        data.setValue(apiResponse.data);
                        saveToCache(KEY_CACHE_ALL, apiResponse.data);
                    } else {
                        loadFromCache(KEY_CACHE_ALL, data);
                    }
                } else {
                    loadFromCache(KEY_CACHE_ALL, data);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Cinema>>> call, Throwable t) {
                loadFromCache(KEY_CACHE_ALL, data);
            }
        });
        return data;
    }

    public MutableLiveData<List<Cinema>> getCinemasByCity(String city) {
        MutableLiveData<List<Cinema>> data = new MutableLiveData<>();
        String cacheKey = KEY_CACHE_CITY_PREFIX + city;
        cinemaApi.getCinemasByCity(city).enqueue(new Callback<ApiResponse<List<Cinema>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Cinema>>> call, Response<ApiResponse<List<Cinema>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<Cinema>> apiResponse = response.body();
                    if (apiResponse.success && apiResponse.data != null) {
                        data.setValue(apiResponse.data);
                        saveToCache(cacheKey, apiResponse.data);
                    } else {
                        loadFromCache(cacheKey, data);
                    }
                } else {
                    loadFromCache(cacheKey, data);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Cinema>>> call, Throwable t) {
                loadFromCache(cacheKey, data);
            }
        });
        return data;
    }

    public MutableLiveData<Cinema> getCinemaById(Long id) {
        MutableLiveData<Cinema> data = new MutableLiveData<>();
        cinemaApi.getCinemaById(id).enqueue(new Callback<ApiResponse<Cinema>>() {
            @Override
            public void onResponse(Call<ApiResponse<Cinema>> call, Response<ApiResponse<Cinema>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    data.setValue(response.body().data);
                } else {
                    data.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Cinema>> call, Throwable t) {
                data.setValue(null);
            }
        });
        return data;
    }

    private void saveToCache(String key, List<Cinema> list) {
        try {
            String json = gson.toJson(list);
            cachePrefs.edit().putString(key, json).apply();
        } catch (Exception e) {
            Log.e(TAG, "Error saving cinema cache", e);
        }
    }

    private void loadFromCache(String key, MutableLiveData<List<Cinema>> liveData) {
        try {
            String json = cachePrefs.getString(key, null);
            if (json != null) {
                Type type = new TypeToken<List<Cinema>>(){}.getType();
                List<Cinema> list = gson.fromJson(json, type);
                liveData.setValue(list);
                Log.d(TAG, "Loaded cinemas from offline cache: " + list.size());
            } else {
                liveData.setValue(null);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading cinema cache", e);
            liveData.setValue(null);
        }
    }
}
