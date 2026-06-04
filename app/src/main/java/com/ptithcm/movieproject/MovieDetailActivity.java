package com.ptithcm.movieproject;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.ptithcm.movieproject.adapters.ShowtimeAdapter;
import com.ptithcm.movieproject.models.Movie;
import com.ptithcm.movieproject.models.ShowtimeDTO;
import com.ptithcm.movieproject.viewmodels.MovieViewModel;
import com.ptithcm.movieproject.viewmodels.ShowtimeViewModel;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MovieDetailActivity extends AppCompatActivity implements ShowtimeAdapter.OnBookClickListener {
    private ImageView ivBanner, ivPoster;
    private TextView tvTitle, tvGenre, tvSynopsis, tvSelectedDate, tvEmptyShowtimes;
    private Button btnWatchTrailer, btnChangeDate;
    private RecyclerView rvShowtimes;
    private ProgressBar progressBar;

    private MovieViewModel movieViewModel;
    private ShowtimeViewModel showtimeViewModel;
    private ShowtimeAdapter showtimeAdapter;
    private List<ShowtimeDTO> showtimeList;

    private Long movieId;
    private String selectedDate;
    private Calendar calendar;
    private String trailerUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        movieId = getIntent().getLongExtra("movie_id", -1L);
        if (movieId == -1L) {
            Toast.makeText(this, "Không tìm thấy phim!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ivBanner = findViewById(R.id.ivBanner);
        ivPoster = findViewById(R.id.ivPosterDetail);
        tvTitle = findViewById(R.id.tvTitleDetail);
        tvGenre = findViewById(R.id.tvGenreDetail);
        tvSynopsis = findViewById(R.id.tvSynopsis);
        btnWatchTrailer = findViewById(R.id.btnWatchTrailer);
        tvSelectedDate = findViewById(R.id.tvSelectedDateMovie);
        btnChangeDate = findViewById(R.id.btnChangeDateMovie);
        rvShowtimes = findViewById(R.id.rvMovieShowtimes);
        progressBar = findViewById(R.id.progressBarMovie);
        tvEmptyShowtimes = findViewById(R.id.tvEmptyShowtimesMovie);

        movieViewModel = new ViewModelProvider(this).get(MovieViewModel.class);
        showtimeViewModel = new ViewModelProvider(this).get(ShowtimeViewModel.class);

        showtimeList = new ArrayList<>();
        showtimeAdapter = new ShowtimeAdapter(showtimeList, true, this);
        rvShowtimes.setLayoutManager(new LinearLayoutManager(this));
        rvShowtimes.setAdapter(showtimeAdapter);

        // Configure default date (today)
        calendar = Calendar.getInstance();
        updateSelectedDateLabel();

        // Load details
        loadMovieDetails();

        // Load showtimes
        loadShowtimes();

        btnChangeDate.setOnClickListener(v -> openDatePicker());

        btnWatchTrailer.setOnClickListener(v -> {
            if (trailerUrl != null && !trailerUrl.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(trailerUrl));
                startActivity(intent);
            } else {
                Toast.makeText(this, "Không có link trailer!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadMovieDetails() {
        movieViewModel.getMovieById(movieId).observe(this, movie -> {
            if (movie != null) {
                tvTitle.setText(movie.getTitle());
                if (movie.getGenres() != null) {
                    tvGenre.setText(String.join(", ", movie.getGenres()) + " • " + movie.duration + "m");
                } else {
                    tvGenre.setText(movie.duration + "m");
                }
                tvSynopsis.setText(movie.description);
                trailerUrl = movie.getTrailerUrl();

                Glide.with(this)
                        .load(movie.getBannerUrl() != null && !movie.getBannerUrl().isEmpty() ? movie.getBannerUrl() : movie.getPosterUrl())
                        .placeholder(R.drawable.placeholder)
                        .into(ivBanner);

                Glide.with(this)
                        .load(movie.getPosterUrl())
                        .placeholder(R.drawable.placeholder)
                        .into(ivPoster);
            }
        });
    }

    private void loadShowtimes() {
        progressBar.setVisibility(View.VISIBLE);
        rvShowtimes.setVisibility(View.GONE);
        tvEmptyShowtimes.setVisibility(View.GONE);

        showtimeViewModel.getShowtimesByMovie(movieId, selectedDate).observe(this, showtimes -> {
            progressBar.setVisibility(View.GONE);
            if (showtimes != null && !showtimes.isEmpty()) {
                showtimeList.clear();
                showtimeList.addAll(showtimes);
                showtimeAdapter.notifyDataSetChanged();
                rvShowtimes.setVisibility(View.VISIBLE);
            } else {
                showtimeList.clear();
                showtimeAdapter.notifyDataSetChanged();
                tvEmptyShowtimes.setVisibility(View.VISIBLE);
            }
        });
    }

    private void openDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    updateSelectedDateLabel();
                    loadShowtimes();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void updateSelectedDateLabel() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        selectedDate = sdf.format(calendar.getTime());
        tvSelectedDate.setText("Ngày chiếu: " + selectedDate);
    }

    @Override
    public void onBookClick(ShowtimeDTO showtime) {
        Intent intent = new Intent(this, SelectSeatActivity.class);
        intent.putExtra("showtime_id", showtime.id);
        intent.putExtra("base_price", showtime.basePrice);
        startActivity(intent);
    }
}
