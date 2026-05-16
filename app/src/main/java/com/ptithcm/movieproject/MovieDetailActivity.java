package com.ptithcm.movieproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;

public class MovieDetailActivity extends AppCompatActivity {
    private ImageView ivBanner, ivPoster;
    private TextView tvTitle, tvGenre, tvSynopsis;
    private Button btnSelectSeat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        ivBanner = findViewById(R.id.ivBanner);
        ivPoster = findViewById(R.id.ivPosterDetail);
        tvTitle = findViewById(R.id.tvTitleDetail);
        tvGenre = findViewById(R.id.tvGenreDetail);
        tvSynopsis = findViewById(R.id.tvSynopsis);
        btnSelectSeat = findViewById(R.id.btnSelectSeat);

        // Giả định dữ liệu lấy từ intent
        tvTitle.setText("Spider-Man: Across the Spider-Verse");
        tvGenre.setText("Hành động, Viễn tưởng • 2h 20m");
        tvSynopsis.setText("Nối tiếp hành trình của Miles Morales, người nhện thiếu niên tình cờ gặp gỡ thêm nhiều người nhện từ các vũ trụ khác nhau...");

        Glide.with(this).load("https://images.unsplash.com/photo-1612036782180-6f0b6cd846fe?auto=format&fit=crop&q=80&w=1200").into(ivBanner);
        Glide.with(this).load("https://images.unsplash.com/photo-1635805737707-575885ab0820?auto=format&fit=crop&q=80&w=400").into(ivPoster);

        btnSelectSeat.setOnClickListener(v -> {
            Intent intent = new Intent(MovieDetailActivity.this, SelectSeatActivity.class);
            startActivity(intent);
        });
    }
}
