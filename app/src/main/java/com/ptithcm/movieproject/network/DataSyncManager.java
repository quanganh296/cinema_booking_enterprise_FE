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
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DataSyncManager {
    private static final String TAG = "DataSyncManager";

    public static void syncDataWithBackendApi(final MainActivity activity) {
        if (activity == null) {
            Log.e(TAG, "Activity is null, skipping sync.");
            return;
        }
        
        MovieBookingApi api = ApiClient.getInstance().getApi();
        if (api == null) {
            Log.e(TAG, "API Client is null, skipping sync.");
            activity.handleBackendFailure();
            return;
        }

        // 1. Sync NOW_SHOWING (Now Playing) Movies directly from MySQL Backend
        api.getMovies("NOW_SHOWING", 0, 100).enqueue(new Callback<ApiResponse<PagedResponseMovieResponseDTO>>() {
            @Override
            public void onResponse(
                    Call<ApiResponse<PagedResponseMovieResponseDTO>> call,
                    Response<ApiResponse<PagedResponseMovieResponseDTO>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                    activity.handleBackendSuccess();
                    List<MovieResponseDTO> list = response.body().getData().getContent();
                    if (list != null && !list.isEmpty()) {
                        // Merge into main movieResponseDTOList cache
                        for (MovieResponseDTO item : list) {
                            boolean exists = false;
                            for (MovieResponseDTO existing : activity.movieResponseDTOList) {
                                if (existing.getId() != null && existing.getId().equals(item.getId())) {
                                    exists = true;
                                    break;
                                }
                            }
                            if (!exists) {
                                activity.movieResponseDTOList.add(item);
                            }
                        }

                        // Map directly to UI model list without using SQLite
                        activity.runOnUiThread(() -> {
                            activity.nowShowingMoviesList.clear();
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
                                com.ptithcm.movieproject.models.NowShowingMovie nowMovie = new com.ptithcm.movieproject.models.NowShowingMovie(
                                    item.getTitle(),
                                    genres,
                                    item.getPosterUrl() != null ? item.getPosterUrl() : "",
                                    item.getDurationMinutes() != null ? item.getDurationMinutes() : 120
                                );
                                activity.nowShowingMoviesList.add(nowMovie);
                            }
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

        // 2. Sync COMING_SOON Movies directly from MySQL Backend
        api.getComingSoonMovies(0, 100).enqueue(new Callback<ApiResponse<PagedResponseMovieResponseDTO>>() {
            @Override
            public void onResponse(
                    Call<ApiResponse<PagedResponseMovieResponseDTO>> call,
                    Response<ApiResponse<PagedResponseMovieResponseDTO>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                    List<MovieResponseDTO> list = response.body().getData().getContent();
                    if (list != null && !list.isEmpty()) {
                        // Merge into main movieResponseDTOList cache
                        for (MovieResponseDTO item : list) {
                            boolean exists = false;
                            for (MovieResponseDTO existing : activity.movieResponseDTOList) {
                                if (existing.getId() != null && existing.getId().equals(item.getId())) {
                                    exists = true;
                                    break;
                                }
                            }
                            if (!exists) {
                                activity.movieResponseDTOList.add(item);
                            }
                        }

                        // Map directly to UI model list without using SQLite
                        activity.runOnUiThread(() -> {
                            activity.comingSoonMoviesList.clear();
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
                                com.ptithcm.movieproject.models.ComingSoonMovie soonMovie = new com.ptithcm.movieproject.models.ComingSoonMovie(
                                    item.getTitle(),
                                    item.getReleaseDate() != null ? item.getReleaseDate() : "Coming soon",
                                    genres,
                                    item.getDescription() != null ? item.getDescription() : "",
                                    item.getPosterUrl() != null ? item.getPosterUrl() : "",
                                    item.getDurationMinutes() != null ? item.getDurationMinutes() : 120
                                );
                                activity.comingSoonMoviesList.add(soonMovie);
                            }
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
                            activity.rawPromotionsList.clear();
                            activity.rawPromotionsList.addAll(list);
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
