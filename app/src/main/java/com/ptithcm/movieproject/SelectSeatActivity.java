package com.ptithcm.movieproject;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.ptithcm.movieproject.adapters.ComboAdapter;
import com.ptithcm.movieproject.adapters.SeatAdapter;
import com.ptithcm.movieproject.models.Combo;
import com.ptithcm.movieproject.response.BookingResponse;
import com.ptithcm.movieproject.response.ShowtimeSeatResponse;
import com.ptithcm.movieproject.storage.BookingPreferences;
import com.ptithcm.movieproject.storage.TokenManager;
import com.ptithcm.movieproject.viewmodels.BookingViewModel;
import com.ptithcm.movieproject.viewmodels.ConcessionPromotionViewModel;
import com.ptithcm.movieproject.viewmodels.SeatViewModel;
import java.util.ArrayList;
import java.util.List;

public class SelectSeatActivity extends AppCompatActivity {
    private Button btnConfirm;
    private TextView tvTotal;
    private RecyclerView rvSeats;
    private RecyclerView rvCombos;
    private EditText etPromoCode;
    private Button btnApplyPromo;

    private SeatAdapter seatAdapter;
    private List<ShowtimeSeatResponse> seatList;
    private ComboAdapter comboAdapter;
    private List<Combo> comboList;

    private SeatViewModel seatViewModel;
    private ConcessionPromotionViewModel concessionPromotionViewModel;
    private BookingViewModel bookingViewModel;
    private TokenManager tokenManager;
    private BookingPreferences bookingPrefs;

    private Long showtimeId;
    private double basePrice = 0;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_seat);

        showtimeId = getIntent().getLongExtra("showtime_id", -1L);
        basePrice = getIntent().getDoubleExtra("base_price", 0.0);

        if (showtimeId == -1L) {
            Toast.makeText(this, "Không tìm thấy thông tin suất chiếu!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnConfirm = findViewById(R.id.btnConfirmSeat);
        tvTotal = findViewById(R.id.tvTotalSeat);
        rvSeats = findViewById(R.id.rvSeats);
        rvCombos = findViewById(R.id.rvCombos);
        etPromoCode = findViewById(R.id.etPromoCode);
        btnApplyPromo = findViewById(R.id.btnApplyPromo);

        tokenManager = TokenManager.getInstance(this);
        bookingPrefs = BookingPreferences.getInstance(this);

        seatViewModel = new ViewModelProvider(this).get(SeatViewModel.class);
        concessionPromotionViewModel = new ViewModelProvider(this).get(ConcessionPromotionViewModel.class);
        bookingViewModel = new ViewModelProvider(this).get(BookingViewModel.class);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Đang xử lý...");
        progressDialog.setCancelable(false);

        // Setup Seats List
        seatList = new ArrayList<>();
        // Default layout manager (grid), will change column dynamically based on seat capacity
        rvSeats.setLayoutManager(new GridLayoutManager(this, 10));
        seatAdapter = new SeatAdapter(seatList, (selectedSeats, totalAmount) -> calculateTotal());
        rvSeats.setAdapter(seatAdapter);

        // Setup Combos List
        comboList = new ArrayList<>();
        rvCombos.setLayoutManager(new LinearLayoutManager(this));
        comboAdapter = new ComboAdapter(comboList, updatedCombos -> calculateTotal());
        rvCombos.setAdapter(comboAdapter);

        loadSeatMap();
        loadCombos();

        btnApplyPromo.setOnClickListener(v -> {
            String code = etPromoCode.getText().toString().trim();
            if (code.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập mã khuyến mãi", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Đã ghi nhận mã voucher: " + code + ". Hệ thống sẽ áp dụng khi thanh toán.", Toast.LENGTH_LONG).show();
            }
        });

        btnConfirm.setOnClickListener(v -> performBookingFlow());

        calculateTotal();
    }

    private void loadSeatMap() {
        progressDialog.show();
        seatViewModel.getSeatsByShowtime(showtimeId).observe(this, seats -> {
            progressDialog.dismiss();
            if (seats != null && !seats.isEmpty()) {
                seatList.clear();
                seatList.addAll(seats);

                // Map seat names programmatically
                int size = seatList.size();
                int cols = size <= 50 ? 10 : 15; // 10 columns for VIP (<=50 seats), 15 columns for standard
                for (int i = 0; i < size; i++) {
                    ShowtimeSeatResponse seat = seatList.get(i);
                    char row = (char) ('A' + (i / cols));
                    int col = (i % cols) + 1;
                    seat.seatName = row + "" + col;
                }

                rvSeats.setLayoutManager(new GridLayoutManager(this, cols));
                seatAdapter.notifyDataSetChanged();
            } else {
                Toast.makeText(this, "Không thể tải sơ đồ ghế. Vui lòng thử lại!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadCombos() {
        concessionPromotionViewModel.getCombos().observe(this, combos -> {
            if (combos != null) {
                comboList.clear();
                comboList.addAll(combos);
                comboAdapter.notifyDataSetChanged();
            }
        });
    }

    private void calculateTotal() {
        double seatTotal = 0;
        int selectedCount = 0;
        for (ShowtimeSeatResponse s : seatList) {
            if (s.isSelected) {
                seatTotal += s.price;
                selectedCount++;
            }
        }

        double comboTotal = 0;
        for (Combo c : comboList) {
            if (c.quantity > 0) {
                comboTotal += c.getPrice() * c.quantity;
            }
        }

        double finalTotal = seatTotal + comboTotal;
        tvTotal.setText(String.format("Tổng cộng: %,.0f VNĐ (%d ghế)", finalTotal, selectedCount));
    }

    private void performBookingFlow() {
        List<Long> selectedSeatIds = new ArrayList<>();
        double seatTotal = 0;
        for (ShowtimeSeatResponse s : seatList) {
            if (s.isSelected) {
                selectedSeatIds.add(s.seatId); // BookingRequest needs actual seat_id
                seatTotal += s.price;
            }
        }

        if (selectedSeatIds.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn ít nhất 1 vị trí ghế!", Toast.LENGTH_SHORT).show();
            return;
        }

        Long userId = tokenManager.getUserId();
        if (userId == null) {
            Toast.makeText(this, "Vui lòng đăng nhập lại!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        final double finalSeatTotal = seatTotal;

        progressDialog.setMessage("Đang tạo đơn hàng...");
        progressDialog.show();

        // Step 1: Create booking
        bookingViewModel.createBooking(userId, showtimeId, selectedSeatIds).observe(this, bookingRes -> {
            if (bookingRes != null && bookingRes.success && bookingRes.data != null) {
                BookingResponse booking = bookingRes.data;

                // Step 2: Add selected combos
                List<Combo> selectedCombos = new ArrayList<>();
                double comboTotal = 0;
                for (Combo c : comboList) {
                    if (c.quantity > 0) {
                        selectedCombos.add(c);
                        comboTotal += c.getPrice() * c.quantity;
                    }
                }

                final double finalComboTotal = comboTotal;
                addCombos(booking.id, selectedCombos, 0, () -> {
                    // Step 3: Apply promotion
                    applyPromotion(booking.id, () -> {
                        // Step 4: Confirm Booking to transition status PENDING -> CONFIRMED
                        bookingViewModel.confirmBooking(booking.id).observe(this, confirmRes -> {
                            progressDialog.dismiss();

                            // Construct local updated response and cache it
                            booking.subtotalFood = finalComboTotal;
                            booking.finalAmount = finalSeatTotal + finalComboTotal;
                            booking.status = "CONFIRMED";
                            bookingPrefs.saveActiveBooking(booking);

                            Toast.makeText(this, "Đã tạo đơn đặt vé thành công!", Toast.LENGTH_SHORT).show();

                            // Redirect to Payment Screen
                            Intent intent = new Intent(this, PaymentActivity.class);
                            intent.putExtra("booking_id", booking.id);
                            intent.putExtra("total_price", (int) (finalSeatTotal + finalComboTotal));
                            startActivity(intent);
                            finish();
                        });
                    });
                });
            } else {
                progressDialog.dismiss();
                String errMsg = bookingRes != null && bookingRes.message != null ? bookingRes.message : "Đặt vé thất bại. Vui lòng thử lại!";
                Toast.makeText(this, errMsg, Toast.LENGTH_LONG).show();
            }
        });
    }

    private interface OnChainCompleteListener {
        void onComplete();
    }

    private void addCombos(Long bookingId, List<Combo> selectedCombos, int index, OnChainCompleteListener completeListener) {
        if (index >= selectedCombos.size()) {
            completeListener.onComplete();
            return;
        }

        Combo combo = selectedCombos.get(index);
        concessionPromotionViewModel.addComboToBooking(bookingId, combo.getId(), combo.quantity).observe(this, res -> {
            if (res == null || !res.success) {
                Toast.makeText(this, "Không thể thêm combo: " + combo.getName(), Toast.LENGTH_SHORT).show();
            }
            addCombos(bookingId, selectedCombos, index + 1, completeListener);
        });
    }

    private void applyPromotion(Long bookingId, OnChainCompleteListener completeListener) {
        String code = etPromoCode.getText().toString().trim();
        if (code.isEmpty()) {
            completeListener.onComplete();
            return;
        }

        concessionPromotionViewModel.applyPromotion(bookingId, code).observe(this, res -> {
            if (res != null && res.success) {
                Toast.makeText(this, "Áp dụng mã giảm giá thành công!", Toast.LENGTH_SHORT).show();
            } else {
                String error = res != null && res.message != null ? res.message : "Mã giảm giá không hợp lệ.";
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
            completeListener.onComplete();
        });
    }
}