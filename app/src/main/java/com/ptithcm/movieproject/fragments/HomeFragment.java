package com.ptithcm.movieproject.fragments;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ptithcm.movieproject.adapters.MovieAdapter;
import com.ptithcm.movieproject.response.MovieResponseDTO;
import com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO;
import com.ptithcm.movieproject.viewmodels.MovieViewModel;

public class HomeFragment extends Fragment {

    private MovieViewModel movieViewModel;
    private MovieAdapter movieAdapter;
    private ProgressBar progressBar;

    public HomeFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        LinearLayout mainLayout = new LinearLayout(getContext());
        mainLayout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(32, 32, 32, 32);

        TextView titleTextView = new TextView(getContext());
        titleTextView.setText("Phim Đang Chiếu");
        titleTextView.setTextSize(24);
        titleTextView.setTypeface(null, android.graphics.Typeface.BOLD);
        titleTextView.setPadding(0, 0, 0, 16);
        mainLayout.addView(titleTextView);

        progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleLarge);
        LinearLayout.LayoutParams progressLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        progressLp.gravity = Gravity.CENTER;
        progressBar.setLayoutParams(progressLp);
        mainLayout.addView(progressBar);

        RecyclerView recyclerView = new RecyclerView(getContext());
        recyclerView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0, 1.0f
        ));
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        movieAdapter = new MovieAdapter(new MovieAdapter.OnMovieClickListener() {
            @Override
            public void onMovieClick(MovieResponseDTO movie) {
                // Handle movie details action
            }
        });
        recyclerView.setAdapter(movieAdapter);
        mainLayout.addView(recyclerView);

        return mainLayout;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        movieViewModel = new MovieViewModel();

        movieViewModel.getMoviesList().observe(getViewLifecycleOwner(), pagedResponse -> {
            if (pagedResponse != null) {
                movieAdapter.setMovies(pagedResponse.getContent());
            }
        });

        movieViewModel.getLoadingState().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading != null) {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }
        });

        movieViewModel.fetchMovies("NOW_SHOWING", 0, 20);
    }
}
