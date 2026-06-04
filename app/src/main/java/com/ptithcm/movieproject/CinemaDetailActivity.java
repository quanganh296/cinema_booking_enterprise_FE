package com.ptithcm.movieproject;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.ptithcm.movieproject.adapters.ShowtimeAdapter;
import com.ptithcm.movieproject.models.Cinema;
import com.ptithcm.movieproject.models.ShowtimeDTO;
import com.ptithcm.movieproject.viewmodels.CinemaViewModel;
import com.ptithcm.movieproject.viewmodels.ShowtimeViewModel;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CinemaDetailActivity extends AppCompatActivity implements ShowtimeAdapter.OnBookClickListener {
    private TextView tvName, tvAddress, tvPhone, tvParking, tvSelectedDate, tvEmptyShowtimes;
    private Button btnChangeDate;
    private RecyclerView rvShowtimes;
    private ProgressBar progressBar;

    private CinemaViewModel cinemaViewModel;
    private ShowtimeViewModel showtimeViewModel;
    private ShowtimeAdapter showtimeAdapter;
    private List<ShowtimeDTO> showtimeList;

    private Long cinemaId;
    private String selectedDate;
    private Calendar calendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cinema_detail);

        cinemaId = getIntent().getLongExtra("cinema_id", -1L);
        if (cinemaId == -1L) {
            Toast.makeText(this, "Không tìm thấy rạp!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvName = findViewById(R.id.tvCinemaNameDetail);
        tvAddress = findViewById(R.id.tvCinemaAddressDetail);
        tvPhone = findViewById(R.id.tvCinemaPhoneDetail);
        tvParking = findViewById(R.id.tvCinemaParking);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        tvEmptyShowtimes = findViewById(R.id.tvEmptyShowtimes);
        btnChangeDate = findViewById(R.id.btnChangeDate);
        rvShowtimes = findViewById(R.id.rvCinemaShowtimes);
        progressBar = findViewById(R.id.progressBar);

        cinemaViewModel = new ViewModelProvider(this).get(CinemaViewModel.class);
        showtimeViewModel = new ViewModelProvider(this).get(ShowtimeViewModel.class);

        showtimeList = new ArrayList<>();
        showtimeAdapter = new ShowtimeAdapter(showtimeList, false, this);
        rvShowtimes.setLayoutManager(new LinearLayoutManager(this));
        rvShowtimes.setAdapter(showtimeAdapter);

        // Configure default date (today)
        calendar = Calendar.getInstance();
        updateSelectedDateLabel();

        // Load Cinema details
        loadCinemaDetails();

        // Load Showtimes
        loadShowtimes();

        btnChangeDate.setOnClickListener(v -> openDatePicker());
    }

    private void loadCinemaDetails() {
        cinemaViewModel.getCinemaById(cinemaId).observe(this, cinema -> {
            if (cinema != null) {
                tvName.setText(cinema.getName());
                tvAddress.setText("Địa chỉ: " + cinema.getAddress());
                tvPhone.setText("Hotline: " + (cinema.getPhone() != null ? cinema.getPhone() : "Chưa cập nhật"));
                tvParking.setText("Gửi xe: " + (cinema.getParkingInfo() != null ? cinema.getParkingInfo() : "Chưa cập nhật"));
            }
        });
    }

    private void loadShowtimes() {
        progressBar.setVisibility(View.VISIBLE);
        rvShowtimes.setVisibility(View.GONE);
        tvEmptyShowtimes.setVisibility(View.GONE);

        showtimeViewModel.getShowtimesByCinema(cinemaId, selectedDate).observe(this, showtimes -> {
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
