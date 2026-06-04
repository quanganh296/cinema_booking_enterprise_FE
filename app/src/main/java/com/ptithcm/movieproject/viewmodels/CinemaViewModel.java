package com.ptithcm.movieproject.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.ptithcm.movieproject.models.Cinema;
import com.ptithcm.movieproject.repositories.CinemaRepository;
import java.util.List;

public class CinemaViewModel extends AndroidViewModel {
    private final CinemaRepository repository;

    public CinemaViewModel(@NonNull Application application) {
        super(application);
        repository = new CinemaRepository(application);
    }

    public LiveData<List<Cinema>> getCinemas() {
        return repository.getCinemas();
    }

    public LiveData<List<Cinema>> getCinemasByCity(String city) {
        return repository.getCinemasByCity(city);
    }

    public LiveData<Cinema> getCinemaById(Long id) {
        return repository.getCinemaById(id);
    }
}
