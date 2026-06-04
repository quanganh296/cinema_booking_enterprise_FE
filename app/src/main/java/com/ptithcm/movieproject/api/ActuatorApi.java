package com.ptithcm.movieproject.api;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;

public interface ActuatorApi {
    @GET("actuator/health")
    Call<ResponseBody> getHealth();
}
