package com.ptithcm.movieproject.api;

import android.content.Context;
import android.text.TextUtils;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static String BASE_URL = "http://10.0.2.2:8080/api/v1/"; // loopback to host PC for Android emulator
    private static ApiClient instance;
    private Retrofit retrofit;
    private MovieBookingApi movieBookingApi;
    private String authToken = "";

    private static Context appContext;

    public static void initialize(Context context) {
        if (context != null) {
            appContext = context.getApplicationContext();
        }
        String savedUrl = context.getSharedPreferences("CinePass_Prefs", Context.MODE_PRIVATE)
                .getString("backend_base_url", "http://10.0.2.2:8080/api/v1/");
        BASE_URL = savedUrl;
        instance = new ApiClient();
    }

    private ApiClient() {
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        Interceptor authInterceptor = new Interceptor() {
            @Override
            public Response intercept(Chain chain) throws IOException {
                Request originalRequest = chain.request();
                Request.Builder builder = originalRequest.newBuilder();

                if (!TextUtils.isEmpty(authToken)) {
                    builder.addHeader("Authorization", "Bearer " + authToken);
                }

                return chain.proceed(builder.build());
            }
        };

        Interceptor connectionCheckInterceptor = new Interceptor() {
            @Override
            public Response intercept(Chain chain) throws IOException {
                if (appContext != null) {
                    android.net.ConnectivityManager cm = (android.net.ConnectivityManager) appContext.getSystemService(Context.CONNECTIVITY_SERVICE);
                    boolean isConnected = false;
                    if (cm != null) {
                        android.net.NetworkInfo activeNetworkInfo = cm.getActiveNetworkInfo();
                        isConnected = activeNetworkInfo != null && activeNetworkInfo.isConnected();
                    }
                    if (!isConnected) {
                        if (com.ptithcm.movieproject.MainActivity.isServerOnline) {
                            com.ptithcm.movieproject.MainActivity.isServerOnline = false;
                            try {
                                android.content.Intent intent = new android.content.Intent(appContext, com.ptithcm.movieproject.activities.ServerOfflineActivity.class);
                                intent.putExtra("no_internet", true);
                                intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                appContext.startActivity(intent);
                            } catch (Exception ex) {
                                ex.printStackTrace();
                            }
                        }
                        throw new IOException("No connection to database: Internet disconnected immediately!");
                    }
                }

                try {
                    return chain.proceed(chain.request());
                } catch (IOException e) {
                    if (com.ptithcm.movieproject.MainActivity.isServerOnline) {
                        com.ptithcm.movieproject.MainActivity.isServerOnline = false;
                        if (appContext != null) {
                            try {
                                android.content.Intent intent = new android.content.Intent(appContext, com.ptithcm.movieproject.activities.ServerOfflineActivity.class);
                                intent.putExtra("no_internet", false);
                                intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                appContext.startActivity(intent);
                            } catch (Exception ex) {
                                ex.printStackTrace();
                            }
                        }
                    }
                    throw e;
                }
            }
        };

        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS) // moderate connection timeout to avoid flaky network errors
                .readTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .addInterceptor(loggingInterceptor)
                .addInterceptor(authInterceptor)
                .addInterceptor(connectionCheckInterceptor)
                .build();

        com.google.gson.Gson gson = new com.google.gson.GsonBuilder()
                .setFieldNamingPolicy(com.google.gson.FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .create();

        retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();

        movieBookingApi = retrofit.create(MovieBookingApi.class);
    }

    public static synchronized ApiClient getInstance() {
        if (instance == null) {
            instance = new ApiClient();
        }
        return instance;
    }

    public static void updateBaseUrl(Context context, String newUrl) {
        if (!newUrl.endsWith("/")) {
            newUrl = newUrl + "/";
        }
        BASE_URL = newUrl;
        context.getSharedPreferences("CinePass_Prefs", Context.MODE_PRIVATE)
                .edit()
                .putString("backend_base_url", newUrl)
                .apply();
        instance = new ApiClient();
    }

    public static String getBaseUrl() {
        return BASE_URL;
    }

    public MovieBookingApi getApi() {
        return movieBookingApi;
    }

    public void setAuthToken(String token) {
        this.authToken = token;
    }

    public void clearAuthToken() {
        this.authToken = "";
    }

    public String getAuthToken() {
        return authToken;
    }
}
