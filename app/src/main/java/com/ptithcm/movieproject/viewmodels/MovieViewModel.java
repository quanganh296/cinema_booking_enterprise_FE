package com.ptithcm.movieproject.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.ptithcm.movieproject.models.Movie;
import com.ptithcm.movieproject.repositories.MovieRepository;
import java.util.List;

public class MovieViewModel extends AndroidViewModel {
    private final MovieRepository repository;

    public MovieViewModel(@NonNull Application application) {
        super(application);
        repository = new MovieRepository(application);
    }

    public LiveData<List<Movie>> getMovies(String status) {
        return repository.getMovies(status);
    }

    public LiveData<List<Movie>> searchMovies(String keyword) {
        return repository.searchMovies(keyword);
    }

    public LiveData<Movie> getMovieById(Long id) {
        return repository.getMovieById(id);
    }
}
