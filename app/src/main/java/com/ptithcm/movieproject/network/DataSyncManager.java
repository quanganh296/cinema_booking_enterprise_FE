package com.ptithcm.movieproject.network;

import android.util.Log;
import com.ptithcm.movieproject.MainActivity;
import com.ptithcm.movieproject.api.ApiClient;
import com.ptithcm.movieproject.api.MovieBookingApi;
import com.ptithcm.movieproject.models.Cinema;
import com.ptithcm.movieproject.models.Promotion;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.CinemaResponse;
import com.ptithcm.movieproject.response.MovieResponseDTO;
import com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO;
import com.ptithcm.movieproject.response.PromotionResponse;
import com.ptithcm.movieproject.storage.MovieDatabaseHelper;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DataSyncManager {
    private static final String TAG = "DataSyncManager";

    public static void syncDataWithBackendApi(final MainActivity activity, final MovieDatabaseHelper movieDbHelper) {
        if (movieDbHelper == null || activity == null) {
            Log.e(TAG, "Database helper or Activity is null, skipping sync.");
            return;
        }
        
        MovieBookingApi api = ApiClient.getInstance().getApi();
        if (api == null) {
            Log.e(TAG, "API Client is null, skipping sync.");
            activity.handleBackendFailure();
            return;
        }

        // 1. Sync NOW_SHOWING (Now Playing) Movies
        api.getMovies("NOW_SHOWING", 0, 100).enqueue(new Callback<ApiResponse<PagedResponseMovieResponseDTO>>() {
            @Override
            public void onResponse(
                    Call<ApiResponse<PagedResponseMovieResponseDTO>> call,
                    Response<ApiResponse<PagedResponseMovieResponseDTO>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                    activity.handleBackendSuccess();
                    List<MovieResponseDTO> list = response.body().getData().getContent();
                    if (list != null && !list.isEmpty()) {
                        movieDbHelper.clearAllMoviesByType("NOW_SHOWING");
                        for (MovieResponseDTO item : list) {
                            String genres = "Hành động, Viễn tưởng";
                            if (item.getGenreNames() != null && !item.getGenreNames().isEmpty()) {
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                    genres = String.join(", ", item.getGenreNames());
                                } else {
                                    StringBuilder sb = new StringBuilder();
                                    for (int s = 0; s < item.getGenreNames().size(); s++) {
                                        sb.append(item.getGenreNames().get(s));
                                        if (s < item.getGenreNames().size() - 1) {
                                            sb.append(", ");
                                        }
                                    }
                                    genres = sb.toString();
                                }
                            }
                            String ageLimitStr = "P";
                            if (item.getAgeLimit() != null) {
                                if (item.getAgeLimit() >= 18) ageLimitStr = "T18";
                                else if (item.getAgeLimit() >= 16) ageLimitStr = "T16";
                                else if (item.getAgeLimit() >= 13) ageLimitStr = "T13";
                            }
                            movieDbHelper.insertOrUpdateMovie(
                                item.getTitle(),
                                genres,
                                ageLimitStr,
                                item.getDescription(),
                                item.getPosterUrl(),
                                item.getPosterUrl(),
                                "NOW_SHOWING",
                                item.getDurationMinutes() != null ? item.getDurationMinutes() : 120
                            );
                        }
                        activity.runOnUiThread(() -> {
                            activity.nowShowingMoviesList.clear();
                            activity.nowShowingMoviesList.addAll(movieDbHelper.getAllNowShowing());
                            activity.chooseRandomHotMovies();
                        });
                    }
                } else {
                    activity.handleBackendFailure();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<PagedResponseMovieResponseDTO>> call, Throwable t) {
                Log.e(TAG, "Failed to fetch NOW_SHOWING: " + t.getMessage());
                activity.handleBackendFailure();
            }
        });

        // 2. Sync COMING_SOON Movies
        api.getComingSoonMovies(0, 100).enqueue(new Callback<ApiResponse<PagedResponseMovieResponseDTO>>() {
            @Override
            public void onResponse(
                    Call<ApiResponse<PagedResponseMovieResponseDTO>> call,
                    Response<ApiResponse<PagedResponseMovieResponseDTO>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                    List<MovieResponseDTO> list = response.body().getData().getContent();
                    if (list != null && !list.isEmpty()) {
                        movieDbHelper.clearAllMoviesByType("COMING_SOON");
                        for (MovieResponseDTO item : list) {
                            String genres = "Hành động, Viễn tưởng";
                            if (item.getGenreNames() != null && !item.getGenreNames().isEmpty()) {
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                    genres = String.join(", ", item.getGenreNames());
                                } else {
                                    StringBuilder sb = new StringBuilder();
                                    for (int s = 0; s < item.getGenreNames().size(); s++) {
                                        sb.append(item.getGenreNames().get(s));
                                        if (s < item.getGenreNames().size() - 1) {
                                            sb.append(", ");
                                        }
                                    }
                                    genres = sb.toString();
                                }
                            }
                            movieDbHelper.insertOrUpdateMovie(
                                item.getTitle(),
                                genres,
                                item.getReleaseDate() != null ? item.getReleaseDate() : "Coming soon",
                                item.getDescription(),
                                item.getPosterUrl(),
                                item.getPosterUrl(),
                                "COMING_SOON",
                                item.getDurationMinutes() != null ? item.getDurationMinutes() : 120
                            );
                        }
                        activity.runOnUiThread(() -> {
                            activity.comingSoonMoviesList.clear();
                            activity.comingSoonMoviesList.addAll(movieDbHelper.getAllComingSoon());
                        });
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<PagedResponseMovieResponseDTO>> call, Throwable t) {
                Log.e(TAG, "Failed to fetch COMING_SOON: " + t.getMessage());
            }
        });

        // 3. Sync Cinemas
        api.getAllCinemas().enqueue(new Callback<ApiResponse<List<CinemaResponse>>>() {
            @Override
            public void onResponse(
                    Call<ApiResponse<List<CinemaResponse>>> call,
                    Response<ApiResponse<List<CinemaResponse>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                    List<CinemaResponse> list = response.body().getData();
                    if (list != null && !list.isEmpty()) {
                        activity.runOnUiThread(() -> {
                            activity.cinemasList.clear();
                            String[] colors = {"#1E3A8A", "#7C2D12", "#065F46", "#B91C1C", "#6B21A8"};
                            int colorIdx = 0;
                            for (CinemaResponse cr : list) {
                                String color = colors[colorIdx % colors.length];
                                colorIdx++;
                                activity.cinemasList.add(new Cinema(
                                    cr.getName(),
                                    cr.getAddress(),
                                    "08:30 - Midnight",
                                    cr.getPhone() != null ? cr.getPhone() : "1900 1234",
                                    color
                                ));
                            }
                        });
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<CinemaResponse>>> call, Throwable t) {
                Log.e(TAG, "Failed to load cinemas: " + t.getMessage());
            }
        });

        // 4. Sync Promotions
        api.getAllPromotions().enqueue(new Callback<ApiResponse<List<PromotionResponse>>>() {
            @Override
            public void onResponse(
                    Call<ApiResponse<List<PromotionResponse>>> call,
                    Response<ApiResponse<List<PromotionResponse>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                    List<PromotionResponse> list = response.body().getData();
                    if (list != null && !list.isEmpty()) {
                        activity.runOnUiThread(() -> {
                            activity.promotionsList.clear();
                            for (PromotionResponse pr : list) {
                                String details = "Mã ưu đãi: " + pr.getCode() + "\nLoại giảm giá: " + pr.getDiscountType() + "\nGiá trị: " + pr.getDiscountValue() + "\nÁp dụng cho đơn từ: " + pr.getMinOrderValue() + "đ\nHạn sử dụng: " + pr.getEndTime();
                                Promotion p = new Promotion(
                                    pr.getCode(),
                                    pr.getDescription() != null ? pr.getDescription() : "Khuyến mãi hấp dẫn",
                                    details,
                                    "ic_gift"
                                );
                                activity.promotionsList.add(p);
                            }
                        });
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<PromotionResponse>>> call, Throwable t) {
                Log.e(TAG, "Failed to load promotions: " + t.getMessage());
            }
        });
    }
}
