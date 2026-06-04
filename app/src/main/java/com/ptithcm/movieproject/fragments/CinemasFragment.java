package com.ptithcm.movieproject.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.CinemaDetailActivity;
import com.ptithcm.movieproject.adapters.CinemaAdapter;
import com.ptithcm.movieproject.models.Cinema;
import com.ptithcm.movieproject.viewmodels.CinemaViewModel;
import java.util.ArrayList;
import java.util.List;

public class CinemasFragment extends Fragment implements CinemaAdapter.OnCinemaClickListener {
    private Spinner spinnerCity;
    private RecyclerView rvCinemas;
    private ProgressBar progressBar;
    private TextView tvEmptyState;

    private CinemaViewModel cinemaViewModel;
    private CinemaAdapter cinemaAdapter;
    private List<Cinema> cinemaList;
    
    private final String[] cities = {"Tất cả", "Hồ Chí Minh", "Hà Nội"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cinemas, container, false);

        spinnerCity = view.findViewById(R.id.spinnerCity);
        rvCinemas = view.findViewById(R.id.rvCinemas);
        progressBar = view.findViewById(R.id.progressBar);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);

        cinemaList = new ArrayList<>();
        cinemaAdapter = new CinemaAdapter(cinemaList, this);
        rvCinemas.setLayoutManager(new LinearLayoutManager(getContext()));
        rvCinemas.setAdapter(cinemaAdapter);

        cinemaViewModel = new ViewModelProvider(this).get(CinemaViewModel.class);

        // Configure spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, cities);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCity.setAdapter(adapter);

        spinnerCity.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCity = cities[position];
                if (selectedCity.equals("Tất cả")) {
                    loadAllCinemas();
                } else {
                    loadCinemasByCity(selectedCity);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        return view;
    }

    private void loadAllCinemas() {
        progressBar.setVisibility(View.VISIBLE);
        rvCinemas.setVisibility(View.GONE);
        tvEmptyState.setVisibility(View.GONE);

        cinemaViewModel.getCinemas().observe(getViewLifecycleOwner(), cinemas -> {
            progressBar.setVisibility(View.GONE);
            if (cinemas != null && !cinemas.isEmpty()) {
                cinemaList.clear();
                cinemaList.addAll(cinemas);
                cinemaAdapter.notifyDataSetChanged();
                rvCinemas.setVisibility(View.VISIBLE);
            } else {
                cinemaList.clear();
                cinemaAdapter.notifyDataSetChanged();
                tvEmptyState.setVisibility(View.VISIBLE);
            }
        });
    }

    private void loadCinemasByCity(String city) {
        progressBar.setVisibility(View.VISIBLE);
        rvCinemas.setVisibility(View.GONE);
        tvEmptyState.setVisibility(View.GONE);

        cinemaViewModel.getCinemasByCity(city).observe(getViewLifecycleOwner(), cinemas -> {
            progressBar.setVisibility(View.GONE);
            if (cinemas != null && !cinemas.isEmpty()) {
                cinemaList.clear();
                cinemaList.addAll(cinemas);
                cinemaAdapter.notifyDataSetChanged();
                rvCinemas.setVisibility(View.VISIBLE);
            } else {
                cinemaList.clear();
                cinemaAdapter.notifyDataSetChanged();
                tvEmptyState.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void onCinemaClick(Cinema cinema) {
        Intent intent = new Intent(getContext(), CinemaDetailActivity.class);
        intent.putExtra("cinema_id", cinema.getId());
        startActivity(intent);
    }
}
