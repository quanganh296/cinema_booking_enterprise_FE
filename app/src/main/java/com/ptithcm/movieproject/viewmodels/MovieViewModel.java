package com.ptithcm.movieproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ptithcm.movieproject.repositories.MovieRepository;
import com.ptithcm.movieproject.repositories.RepositoryCallback;
import com.ptithcm.movieproject.response.MovieResponseDTO;
import com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO;

public class MovieViewModel extends ViewModel {

    private final MovieRepository movieRepository;

    private final MutableLiveData<PagedResponseMovieResponseDTO> _moviesList = new MutableLiveData<>();
    public LiveData<PagedResponseMovieResponseDTO> getMoviesList() { return _moviesList; }

    private final MutableLiveData<MovieResponseDTO> _movieDetails = new MutableLiveData<>();
    public LiveData<MovieResponseDTO> getMovieDetails() { return _movieDetails; }

    private final MutableLiveData<String> _errorState = new MutableLiveData<>();
    public LiveData<String> getErrorState() { return _errorState; }

    private final MutableLiveData<Boolean> _loadingState = new MutableLiveData<>();
    public LiveData<Boolean> getLoadingState() { return _loadingState; }

    public MovieViewModel() {
        this.movieRepository = new MovieRepository();
    }

    public void fetchMovies(String status, Integer page, Integer size) {
        _loadingState.setValue(true);
        movieRepository.getMovies(status, page, size, new RepositoryCallback<PagedResponseMovieResponseDTO>() {
            @Override
            public void onSuccess(PagedResponseMovieResponseDTO result) {
                _loadingState.setValue(false);
                _moviesList.setValue(result);
            }

            @Override
            public void onError(String errorMessage) {
                _loadingState.setValue(false);
                _errorState.setValue(errorMessage);
            }
        });
    }

    public void fetchMovieDetails(Long movieId) {
        _loadingState.setValue(true);
        movieRepository.getMovieById(movieId, new RepositoryCallback<MovieResponseDTO>() {
            @Override
            public void onSuccess(MovieResponseDTO result) {
                _loadingState.setValue(false);
                _movieDetails.setValue(result);
            }

            @Override
            public void onError(String errorMessage) {
                _loadingState.setValue(false);
                _errorState.setValue(errorMessage);
            }
        });
    }

    public void searchMovies(String keyword, Integer genreId, String country, Integer year, Integer page, Integer size) {
        _loadingState.setValue(true);
        movieRepository.searchMovies(keyword, genreId, country, year, page, size, new RepositoryCallback<PagedResponseMovieResponseDTO>() {
            @Override
            public void onSuccess(PagedResponseMovieResponseDTO result) {
                _loadingState.setValue(false);
                _moviesList.setValue(result);
            }

            @Override
            public void onError(String errorMessage) {
                _loadingState.setValue(false);
                _errorState.setValue(errorMessage);
            }
        });
    }
}
