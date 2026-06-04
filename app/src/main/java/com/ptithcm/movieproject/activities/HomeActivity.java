package com.ptithcm.movieproject.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.adapters.MovieAdapter;
import com.ptithcm.movieproject.viewmodels.MovieViewModel;
import com.ptithcm.movieproject.MovieDetailActivity;

public class HomeActivity extends AppCompatActivity {
    private MovieViewModel movieViewModel;
    private RecyclerView rvMovies;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rvMovies = findViewById(R.id.rvMovies);
        progressBar = findViewById(R.id.progressBar);

        if (rvMovies != null) {
            rvMovies.setLayoutManager(new GridLayoutManager(this, 2));
        }

        movieViewModel = new ViewModelProvider(this).get(MovieViewModel.class);

        loadMovies();
    }

    private void loadMovies() {
        if (progressBar != null) {
            progressBar.setVisibility(View.VISIBLE);
        }
        movieViewModel.getMovies("NOW_SHOWING").observe(this, movies -> {
            if (progressBar != null) {
                progressBar.setVisibility(View.GONE);
            }
            if (movies != null && rvMovies != null) {
                MovieAdapter adapter = new MovieAdapter(movies, movie -> {
                    Intent intent = new Intent(HomeActivity.this, MovieDetailActivity.class);
                    intent.putExtra("MOVIE_ID", movie.getId());
                    startActivity(intent);
                });
                rvMovies.setAdapter(adapter);
            }
        });
    }
}
