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

import com.ptithcm.movieproject.adapters.CinemaAdapter;
import com.ptithcm.movieproject.repositories.CinemaRepository;
import com.ptithcm.movieproject.repositories.RepositoryCallback;
import com.ptithcm.movieproject.response.CinemaResponse;

import java.util.List;

public class CinemasFragment extends Fragment {

    private CinemaAdapter cinemaAdapter;
    private ProgressBar progressBar;
    private CinemaRepository cinemaRepository;

    public CinemasFragment() {}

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
        titleTextView.setText("Danh Sách Rạp Chiếu Phim");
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

        cinemaAdapter = new CinemaAdapter(new CinemaAdapter.OnCinemaClickListener() {
            @Override
            public void onCinemaClick(CinemaResponse cinema) {
                // Navigate or detail show
            }
        });
        recyclerView.setAdapter(cinemaAdapter);
        mainLayout.addView(recyclerView);

        return mainLayout;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        cinemaRepository = new CinemaRepository();

        progressBar.setVisibility(View.VISIBLE);
        cinemaRepository.getAllCinemas(new RepositoryCallback<List<CinemaResponse>>() {
            @Override
            public void onSuccess(List<CinemaResponse> result) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setVisibility(View.GONE);
                            cinemaAdapter.setCinemas(result);
                        }
                    });
                }
            }

            @Override
            public void onError(String errorMessage) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setVisibility(View.GONE);
                        }
                    });
                }
            }
        });
    }
}
