package com.ptithcm.movieproject.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.ptithcm.movieproject.repositories.SeatRepository;
import com.ptithcm.movieproject.response.ShowtimeSeatResponse;
import java.util.List;

public class SeatViewModel extends AndroidViewModel {
    private final SeatRepository repository;

    public SeatViewModel(@NonNull Application application) {
        super(application);
        repository = new SeatRepository(application);
    }

    public LiveData<List<ShowtimeSeatResponse>> getSeatsByShowtime(Long showtimeId) {
        return repository.getSeatsByShowtime(showtimeId);
    }
}
