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

    RecyclerView recyclerNowShowing;
    RecyclerView recyclerUpcoming;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        recyclerNowShowing = findViewById(R.id.recyclerNowShowing);
        recyclerUpcoming = findViewById(R.id.recyclerUpcoming);

        setupNowShowing();
        setupUpcoming();
    }

    private void setupNowShowing() {

        List<Movie> list = new ArrayList<>();

        list.add(new Movie(
                "Avengers Endgame",
                "https://i.imgur.com/tGbaZCY.jpg",
                8.9
        ));

        list.add(new Movie(
                "Batman",
                "https://i.imgur.com/2nCt3Sbl.jpg",
                8.5
        ));

        MovieAdapter adapter = new MovieAdapter(list);

        recyclerNowShowing.setLayoutManager(
                new LinearLayoutManager(
                        this,
                        LinearLayoutManager.HORIZONTAL,
                        false
                )
        );

        recyclerNowShowing.setAdapter(adapter);
    }

    private void setupUpcoming() {

        List<Movie> list = new ArrayList<>();

        list.add(new Movie(
                "Spider Man",
                "https://i.imgur.com/DvpvklR.png",
                9.0
        ));

        list.add(new Movie(
                "Joker 2",
                "https://i.imgur.com/tGbaZCY.jpg",
                8.7
        ));

        MovieAdapter adapter = new MovieAdapter(list);

        recyclerUpcoming.setLayoutManager(
                new LinearLayoutManager(
                        this,
                        LinearLayoutManager.HORIZONTAL,
                        false
                )
        );

        recyclerUpcoming.setAdapter(adapter);
    }
}