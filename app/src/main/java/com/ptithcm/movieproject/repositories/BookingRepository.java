package com.ptithcm.movieproject.repositories;

import com.ptithcm.movieproject.api.ApiClient;
import com.ptithcm.movieproject.api.MovieBookingApi;
import com.ptithcm.movieproject.models.BookingRequest;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.BookingResponse;
import com.ptithcm.movieproject.response.ShowtimeSeatResponse;

import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookingRepository {

    private final MovieBookingApi api;

    public BookingRepository() {
        this.api = ApiClient.getInstance().getApi();
    }

    public void createBooking(BookingRequest request, RepositoryCallback<BookingResponse> callback) {
        api.createBooking(request).enqueue(new Callback<ApiResponse<BookingResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<BookingResponse>> call, Response<ApiResponse<BookingResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<BookingResponse> body = response.body();
                    if (body.isSuccess()) {
                        callback.onSuccess(body.getData());
                    } else {
                        callback.onError(body.getMessage());
                    }
                } else {
                    callback.onError("Đăt vé không thành công (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<BookingResponse>> call, Throwable t) {
                callback.onError(t.getLocalizedMessage());
            }
        });
    }

    public void getBookingsByUser(Long userId, RepositoryCallback<List<BookingResponse>> callback) {
        api.getBookingsByUser(userId).enqueue(new Callback<ApiResponse<List<BookingResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<BookingResponse>>> call, Response<ApiResponse<List<BookingResponse>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<BookingResponse>> body = response.body();
                    if (body.isSuccess()) {
                        callback.onSuccess(body.getData());
                    } else {
                        callback.onError(body.getMessage());
                    }
                } else {
                    callback.onError("Không thể tải danh sách hóa đơn (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<BookingResponse>>> call, Throwable t) {
                callback.onError(t.getLocalizedMessage());
            }
        });
    }

    public void getSeatsByShowtime(Long showtimeId, RepositoryCallback<List<ShowtimeSeatResponse>> callback) {
        api.getSeatsByShowtime(showtimeId).enqueue(new Callback<ApiResponse<List<ShowtimeSeatResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<ShowtimeSeatResponse>>> call, Response<ApiResponse<List<ShowtimeSeatResponse>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<ShowtimeSeatResponse>> body = response.body();
                    if (body.isSuccess()) {
                        callback.onSuccess(body.getData());
                    } else {
                        callback.onError(body.getMessage());
                    }
                } else {
                    callback.onError("Không thể tải sơ đồ ghế (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<ShowtimeSeatResponse>>> call, Throwable t) {
                callback.onError(t.getLocalizedMessage());
            }
        });
    }

    public void addComboToBooking(Long bookingId, Long concessionId, Integer quantity, RepositoryCallback<Void> callback) {
        api.addComboToBooking(bookingId, concessionId, quantity).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<Void> body = response.body();
                    if (body.isSuccess()) {
                        callback.onSuccess(null);
                    } else {
                        callback.onError(body.getMessage());
                    }
                } else {
                    callback.onError("Thêm dịch vụ bắp nước thất bại (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                callback.onError(t.getLocalizedMessage());
            }
        });
    }

    public void applyPromotion(Long bookingId, String code, RepositoryCallback<Void> callback) {
        api.applyPromotion(bookingId, code).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<Void> body = response.body();
                    if (body.isSuccess()) {
                        callback.onSuccess(null);
                    } else {
                        callback.onError(body.getMessage());
                    }
                } else {
                    callback.onError("Áp dụng mã giảm giá thất bại (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                callback.onError(t.getLocalizedMessage());
            }
        });
    }

    public void initiatePayment(Long bookingId, RepositoryCallback<String> callback) {
        api.initiatePayment(bookingId).enqueue(new Callback<ApiResponse<String>>() {
            @Override
            public void onResponse(Call<ApiResponse<String>> call, Response<ApiResponse<String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<String> body = response.body();
                    if (body.isSuccess()) {
                        callback.onSuccess(body.getData());
                    } else {
                        callback.onError(body.getMessage());
                    }
                } else {
                    callback.onError("Thanh toán thất bại (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<String>> call, Throwable t) {
                callback.onError(t.getLocalizedMessage());
            }
        });
    }
}
