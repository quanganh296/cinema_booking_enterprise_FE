package com.ptithcm.movieproject;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.ptithcm.movieproject.adapters.MovieAdapter;
import com.ptithcm.movieproject.models.Movie;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private RecyclerView rvMovies;
    private MovieAdapter movieAdapter;
    private List<Movie> movieList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rvMovies = findViewById(R.id.rvMovies);
        movieList = new ArrayList<>();
        
        // Dữ liệu mẫu
        movieList.add(new Movie("1", "Spider-Man: Across the Spider-Verse", "Hành động, Viễn tưởng", "2h 20m", 4.9, "https://images.unsplash.com/photo-1635805737707-575885ab0820?auto=format&fit=crop&q=80&w=400"));
        movieList.add(new Movie("2", "Oppenheimer", "Lịch sử, Chính kịch", "3h 0m", 4.8, "https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?auto=format&fit=crop&q=80&w=400"));

        movieAdapter = new MovieAdapter(this, movieList);
        rvMovies.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvMovies.setAdapter(movieAdapter);
    }
}
