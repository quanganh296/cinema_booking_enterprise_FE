package com.ptithcm.movieproject.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.ptithcm.movieproject.models.ShowtimeDTO;
import com.ptithcm.movieproject.repositories.ShowtimeRepository;
import java.util.List;

public class ShowtimeViewModel extends AndroidViewModel {
    private final ShowtimeRepository repository;

    public ShowtimeViewModel(@NonNull Application application) {
        super(application);
        repository = new ShowtimeRepository(application);
    }

    public LiveData<List<ShowtimeDTO>> getShowtimesByMovie(Long movieId, String date) {
        return repository.getShowtimesByMovie(movieId, date);
    }

    public LiveData<List<ShowtimeDTO>> getShowtimesByCinema(Long cinemaId, String date) {
        return repository.getShowtimesByCinema(cinemaId, date);
    }
}
