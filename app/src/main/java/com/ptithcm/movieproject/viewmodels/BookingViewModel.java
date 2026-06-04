package com.ptithcm.movieproject.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.ptithcm.movieproject.models.BookingRequest;
import com.ptithcm.movieproject.repositories.BookingRepository;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.BookingResponse;
import java.util.List;

public class BookingViewModel extends AndroidViewModel {
    private final BookingRepository repository;

    public BookingViewModel(@NonNull Application application) {
        super(application);
        repository = new BookingRepository(application);
    }

    public LiveData<ApiResponse<BookingResponse>> createBooking(Long userId, Long showtimeId, List<Long> seatIds) {
        return repository.createBooking(new BookingRequest(userId, showtimeId, seatIds));
    }

    public LiveData<ApiResponse<Void>> confirmBooking(Long id) {
        return repository.confirmBooking(id);
    }

    public LiveData<ApiResponse<Void>> cancelBooking(Long id, Long userId) {
        return repository.cancelBooking(id, userId);
    }
}
