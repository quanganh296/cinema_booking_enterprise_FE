package com.ptithcm.movieproject;

import android.util.Log;

import com.squareup.moshi.Moshi;

import java.io.IOException;

import okhttp3.OkHttpClient;
import okhttp3.ResponseBody;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.moshi.MoshiConverterFactory;

public class ActuatorServiceClient {

    private static final String TAG = "ActuatorServiceClient";
    private static final String BASE_URL = "http://10.0.2.2:8080/api/v1/";

    private ActuatorApi actuatorApi;

    public ActuatorServiceClient() {
        // 1. Configure logging interceptor
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        // 2. Configure OkHttpClient
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .build();

        // 3. Configure Moshi
        Moshi moshi = new Moshi.Builder().build();

        // 4. Configure Retrofit with OkHttpClient and MoshiConverterFactory
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build();

        // 5. Create service
        this.actuatorApi = retrofit.create(ActuatorApi.class);
    }

    public void checkHealth() {
        Call<ResponseBody> call = actuatorApi.getHealth();
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    try {
                        ResponseBody responseBody = response.body();
                        if (responseBody != null) {
                            String responseString = responseBody.string();
                            Log.d(TAG, "Success: " + responseString);
                        } else {
                            Log.d(TAG, "Response body was empty");
                        }
                    } catch (IOException e) {
                        Log.e(TAG, "Error reading response: ", e);
                    }
                } else {
                    int responseCode = response.code();
                    Log.e(TAG, "Request failed with status code: " + responseCode);
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e(TAG, "Request failed: " + t.getMessage(), t);
            }
        });
    }

    public ActuatorApi getApi() {
        return actuatorApi;
    }
}
