package com.ptithcm.movieproject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Url;

public interface ActuatorApi {
    @GET("actuator/health")
    Call<ResponseBody> getHealth();

    @GET
    Call<ResponseBody> getDynamicEndpoint(@Url String url);
}
