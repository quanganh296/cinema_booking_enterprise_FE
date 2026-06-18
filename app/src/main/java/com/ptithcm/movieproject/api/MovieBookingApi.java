package com.ptithcm.movieproject.api;

import com.ptithcm.movieproject.models.*;
import com.ptithcm.movieproject.response.*;

import java.util.List;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.*;

public interface MovieBookingApi {

    // ==========================================
    // AUTH ENPOINTS
    // ==========================================
    @POST("auth/register")
    Call<ApiResponse<Void>> register(@Body RegisterRequest request);

    @POST("auth/login")
    Call<ApiResponse<LoginResponse>> login(@Body LoginRequest request);

    @POST("auth/refresh")
    Call<ApiResponse<LoginResponse>> refreshToken(@Body RefreshTokenRequest request);

    @POST("auth/logout")
    Call<ApiResponse<Void>> logout(@Body RefreshTokenRequest request);

    // ==========================================
    // MOVIES
    // ==========================================
    @GET("movies")
    Call<ApiResponse<PagedResponseMovieResponseDTO>> getMovies(
            @Query("status") String status,
            @Query("page") Integer page,
            @Query("size") Integer size
    );

    @GET("movies/{id}")
    Call<ApiResponse<MovieResponseDTO>> getMovieById(@Path("id") Long id);

    @GET("movies/search")
    Call<ApiResponse<PagedResponseMovieResponseDTO>> searchMovies(
            @Query("keyword") String keyword,
            @Query("genreId") Integer genreId,
            @Query("country") String country,
            @Query("year") Integer year,
            @Query("page") Integer page,
            @Query("size") Integer size
    );

    @GET("movies/coming-soon")
    Call<ApiResponse<PagedResponseMovieResponseDTO>> getComingSoonMovies(
            @Query("page") Integer page,
            @Query("size") Integer size
    );

    @GET("admin/movies/upcoming")
    Call<ApiResponse<PagedResponseMovieResponseDTO>> getUpcomingMovies(
            @Query("page") Integer page,
            @Query("size") Integer size
    );

    @GET("admin/movies/now-playing")
    Call<ApiResponse<PagedResponseMovieResponseDTO>> getNowPlayingMovies(
            @Query("page") Integer page,
            @Query("size") Integer size
    );

    @POST("admin/movies")
    Call<ApiResponse<MovieResponseDTO>> createMovie(@Body MovieCreateRequest request);

    @PUT("admin/movies/{id}")
    Call<ApiResponse<MovieResponseDTO>> updateMovie(@Path("id") Long id, @Body MovieCreateRequest request);

    @DELETE("admin/movies/{id}")
    Call<ApiResponse<Void>> deleteMovie(@Path("id") Long id);

    // ==========================================
    // CINEMAS / THEATERS
    // ==========================================
    @GET("cinemas")
    Call<ApiResponse<List<CinemaResponse>>> getAllCinemas();

    @GET("cinemas/{id}")
    Call<ApiResponse<CinemaResponse>> getCinemaById(@Path("id") Long id);

    @GET("cinemas/city/{city}")
    Call<ApiResponse<List<CinemaResponse>>> getCinemasByCity(@Path("city") String city);

    @GET("cinemas/nearby")
    Call<ApiResponse<List<CinemaResponse>>> getNearbyCinemas(
            @Query("lat") Double lat,
            @Query("lng") Double lng,
            @Query("radius") Double radius
    );

    @GET("admin/theaters")
    Call<ApiResponse<List<CinemaResponse>>> getAllTheaters();

    @POST("admin/theaters")
    Call<ApiResponse<CinemaResponse>> createTheater(@Body CinemaRequest request);

    @GET("admin/theaters/{id}")
    Call<ApiResponse<CinemaResponse>> getTheaterById(@Path("id") Long id);

    @PUT("admin/theaters/{id}")
    Call<ApiResponse<CinemaResponse>> updateTheater(@Path("id") Long id, @Body CinemaRequest request);

    @DELETE("admin/theaters/{id}")
    Call<ApiResponse<Void>> deleteTheater(@Path("id") Long id);

    // ==========================================
    // SHOWTIMES
    // ==========================================
    @GET("showtimes/by-movie")
    Call<ApiResponse<List<Object>>> getShowtimesByMovie(
            @Query("movieId") Long movieId,
            @Query("date") String date // YYYY-MM-DD
    );

    @GET("showtimes/by-cinema")
    Call<ApiResponse<List<Object>>> getShowtimesByCinema(
            @Query("cinemaId") Long cinemaId,
            @Query("date") String date // YYYY-MM-DD
    );

    @GET("admin/showtimes")
    Call<ApiResponse<List<ShowtimeResponse>>> getAllShowtimes();

    @POST("admin/showtimes")
    Call<ApiResponse<ShowtimeResponse>> createShowtime(@Body ShowtimeCreateRequest request);

    // ==========================================
    // SEATS
    // ==========================================
    @GET("seats/showtime/{showtimeId}")
    Call<ApiResponse<List<ShowtimeSeatResponse>>> getSeatsByShowtime(@Path("showtimeId") Long showtimeId);

    @GET("admin/screen-seats/room/{roomId}")
    Call<ApiResponse<List<SeatResponse>>> getSeatsByRoom(@Path("roomId") Long roomId);

    // ==========================================
    // BOOKINGS
    // ==========================================
    @POST("bookings")
    Call<ApiResponse<BookingResponse>> createBooking(@Body BookingRequest request);

    @GET("admin/bookings")
    Call<ApiResponse<List<BookingResponse>>> getAllBookings();

    @GET("admin/bookings/user/{userId}")
    Call<ApiResponse<List<BookingResponse>>> getBookingsByUser(@Path("userId") Long userId);

    @GET("admin/bookings/{id}")
    Call<ApiResponse<BookingResponse>> getBookingById(@Path("id") Long id);

    @PUT("admin/bookings/{id}")
    Call<ApiResponse<Void>> updateBookingStatus(@Path("id") Long id, @Body BookingStatusUpdateRequest request);

    @PUT("bookings/{id}/confirm")
    Call<ApiResponse<Void>> confirmBooking(@Path("id") Long id);

    @PUT("bookings/{id}/cancel")
    Call<ApiResponse<Void>> cancelBooking(@Path("id") Long id, @Query("userId") Long userId);

    // ==========================================
    // CONCESSIONS / COMBOS
    // ==========================================
    @GET("combos")
    Call<ApiResponse<List<ConcessionResponse>>> getCombos();

    @POST("combos/add-to-booking")
    Call<ApiResponse<Void>> addComboToBooking(
            @Query("bookingId") Long bookingId,
            @Query("concessionId") Long concessionId,
            @Query("quantity") Integer quantity
    );

    // ==========================================
    // PROMOTIONS
    // ==========================================
    @GET("promotions")
    Call<ApiResponse<List<com.ptithcm.movieproject.response.PromotionResponse>>> getAllPromotions();

    @POST("promotions/apply")
    Call<ApiResponse<Void>> applyPromotion(
            @Query("bookingId") Long bookingId,
            @Query("code") String code
    );

    @POST("promotions/save")
    Call<ApiResponse<Void>> saveUserPromotion(@Query("promoTitle") String promoTitle);

    @GET("promotions/saved")
    Call<ApiResponse<List<String>>> getUserPromotions();

    // ==========================================
    // PAYMENTS
    // ==========================================
    @POST("payments/initiate")
    Call<ApiResponse<String>> initiatePayment(@Query("bookingId") Long bookingId);

    @POST("payments/webhook")
    Call<ApiResponse<Void>> handleWebhook(@Body Map<String, String> payload);

    @GET("admin/payments/booking/{bookingId}")
    Call<ApiResponse<List<PaymentResponse>>> getPaymentsByBooking(@Path("bookingId") Long bookingId);

    @GET("payment/generate-qr")
    Call<ApiResponse<QRGenerationResponse>> generatePaymentQR(
            @Query("bookingId") Long bookingId,
            @Query("amount") Double amount,
            @Query("memo") String memo
    );

    @GET("payment/check-status/{payment_code}")
    Call<ApiResponse<PaymentCheckStatusResponse>> checkPaymentStatus(
            @Path("payment_code") String paymentCode
    );

    // ==========================================
    // REVIEWS
    // ==========================================
    @POST("reviews")
    Call<ApiResponse<ReviewResponse>> createReview(@Body ReviewRequest request);

    // ==========================================
    // GENRES
    // ==========================================
    @GET("admin/genres")
    Call<ApiResponse<List<GenreResponse>>> getAllGenres();

    // ==========================================
    // STAFF CHECKIN
    // ==========================================
    @POST("staff/checkin")
    Call<ApiResponse<Void>> checkInTicket(
            @Query("qrCode") String qrCode,
            @Query("staffId") Long staffId
    );

    // ==========================================
    // NEWS & REVIEWS & CONFIGS & NOTIFICATIONS (DB Matched)
    // ==========================================
    @GET("news-posts")
    Call<ApiResponse<List<NewsPostResponse>>> getAllNewsPosts();

    @GET("price-configs")
    Call<ApiResponse<List<PriceConfigResponse>>> getAllPriceConfigs();

    @GET("reviews/movie/{movieId}")
    Call<ApiResponse<List<ReviewResponse>>> getReviewsByMovie(@Path("movieId") Long movieId);

    @GET("notifications/user/{userId}")
    Call<ApiResponse<List<NotificationResponse>>> getNotificationsByUser(@Path("userId") Long userId);

    @GET("admin/audit-logs")
    Call<ApiResponse<List<AuditLogResponse>>> getAuditLogs();
}
