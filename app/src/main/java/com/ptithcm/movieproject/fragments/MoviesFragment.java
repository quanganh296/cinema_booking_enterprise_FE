package com.ptithcm.movieproject.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.tabs.TabLayout;
import com.ptithcm.movieproject.MovieDetailActivity;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.adapters.MovieAdapter;
import com.ptithcm.movieproject.models.Movie;
import com.ptithcm.movieproject.viewmodels.MovieViewModel;
import java.util.ArrayList;
import java.util.List;

public class MoviesFragment extends Fragment implements MovieAdapter.OnMovieClickListener {
    private TabLayout tabLayout;
    private RecyclerView rvMovies;
    private EditText etSearch;
    private ImageButton btnSearch;
    private ProgressBar progressBar;
    private TextView tvEmptyState;

    private MovieViewModel movieViewModel;
    private MovieAdapter movieAdapter;
    private List<Movie> movieList;
    
    private String currentStatus = "NOW_SHOWING";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_movies, container, false);

        tabLayout = view.findViewById(R.id.tabLayout);
        rvMovies = view.findViewById(R.id.rvMovies);
        etSearch = view.findViewById(R.id.etSearch);
        btnSearch = view.findViewById(R.id.btnSearch);
        progressBar = view.findViewById(R.id.progressBar);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);

        // Initialize TabLayout
        tabLayout.addTab(tabLayout.newTab().setText("Đang chiếu"));
        tabLayout.addTab(tabLayout.newTab().setText("Sắp chiếu"));

        movieList = new ArrayList<>();
        movieAdapter = new MovieAdapter(movieList, this);
        rvMovies.setLayoutManager(new GridLayoutManager(getContext(), 2));
        rvMovies.setAdapter(movieAdapter);

        movieViewModel = new ViewModelProvider(this).get(MovieViewModel.class);

        // Load default tab
        loadMovies(currentStatus);

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    currentStatus = "NOW_SHOWING";
                } else {
                    currentStatus = "COMING_SOON";
                }
                loadMovies(currentStatus);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        btnSearch.setOnClickListener(v -> {
            String query = etSearch.getText().toString().trim();
            if (!query.isEmpty()) {
                searchMovies(query);
            } else {
                loadMovies(currentStatus);
            }
        });

        return view;
    }

    private void loadMovies(String status) {
        progressBar.setVisibility(View.VISIBLE);
        rvMovies.setVisibility(View.GONE);
        tvEmptyState.setVisibility(View.GONE);

        movieViewModel.getMovies(status).observe(getViewLifecycleOwner(), movies -> {
            progressBar.setVisibility(View.GONE);
            if (movies != null && !movies.isEmpty()) {
                movieList.clear();
                movieList.addAll(movies);
                movieAdapter.notifyDataSetChanged();
                rvMovies.setVisibility(View.VISIBLE);
            } else {
                movieList.clear();
                movieAdapter.notifyDataSetChanged();
                tvEmptyState.setVisibility(View.VISIBLE);
            }
        });
    }

    private void searchMovies(String query) {
        progressBar.setVisibility(View.VISIBLE);
        rvMovies.setVisibility(View.GONE);
        tvEmptyState.setVisibility(View.GONE);

        movieViewModel.searchMovies(query).observe(getViewLifecycleOwner(), movies -> {
            progressBar.setVisibility(View.GONE);
            if (movies != null && !movies.isEmpty()) {
                movieList.clear();
                movieList.addAll(movies);
                movieAdapter.notifyDataSetChanged();
                rvMovies.setVisibility(View.VISIBLE);
            } else {
                movieList.clear();
                movieAdapter.notifyDataSetChanged();
                tvEmptyState.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void onMovieClick(Movie movie) {
        Intent intent = new Intent(getContext(), MovieDetailActivity.class);
        intent.putExtra("movie_id", movie.getId());
        startActivity(intent);
    }
}
