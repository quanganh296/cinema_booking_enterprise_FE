package com.ptithcm.movieproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MovieDetailActivity extends AppCompatActivity {

    Button btnBookNow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        btnBookNow = findViewById(R.id.btnBookNow);

        btnBookNow.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            MovieDetailActivity.this,
                            SelectSeatActivity.class
                    );

            startActivity(intent);

        });
    }
}