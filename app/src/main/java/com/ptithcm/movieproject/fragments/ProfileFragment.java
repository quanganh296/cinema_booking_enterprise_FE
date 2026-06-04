package com.ptithcm.movieproject.fragments;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.ptithcm.movieproject.LoginActivity;
import com.ptithcm.movieproject.PaymentActivity;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.activities.DebugActivity;
import com.ptithcm.movieproject.activities.StaffActivity;
import com.ptithcm.movieproject.response.BookingResponse;
import com.ptithcm.movieproject.storage.BookingPreferences;
import com.ptithcm.movieproject.storage.TokenManager;
import com.ptithcm.movieproject.viewmodels.AuthViewModel;
import com.ptithcm.movieproject.viewmodels.BookingViewModel;

public class ProfileFragment extends Fragment {
    private TextView tvName, tvEmail, tvPhone;
    private View cardActiveBooking;
    private TextView tvBookingCode, tvBookingAmount, tvBookingStatus;
    private Button btnPayBooking, btnCancelBooking, btnStaffMode, btnDebugScreen, btnLogout;

    private TokenManager tokenManager;
    private BookingPreferences bookingPrefs;
    private BookingViewModel bookingViewModel;
    private AuthViewModel authViewModel;
    private ProgressDialog progressDialog;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        tvName = view.findViewById(R.id.tvName);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvPhone = view.findViewById(R.id.tvPhone);
        cardActiveBooking = view.findViewById(R.id.cardActiveBooking);
        tvBookingCode = view.findViewById(R.id.tvBookingCode);
        tvBookingAmount = view.findViewById(R.id.tvBookingAmount);
        tvBookingStatus = view.findViewById(R.id.tvBookingStatus);
        btnPayBooking = view.findViewById(R.id.btnPayBooking);
        btnCancelBooking = view.findViewById(R.id.btnCancelBooking);
        btnStaffMode = view.findViewById(R.id.btnStaffMode);
        btnDebugScreen = view.findViewById(R.id.btnDebugScreen);
        btnLogout = view.findViewById(R.id.btnLogout);

        tokenManager = TokenManager.getInstance(getContext());
        bookingPrefs = BookingPreferences.getInstance(getContext());
        bookingViewModel = new ViewModelProvider(this).get(BookingViewModel.class);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        progressDialog = new ProgressDialog(getContext());
        progressDialog.setMessage("Đang xử lý...");
        progressDialog.setCancelable(false);

        displayUserProfile();
        displayActiveBooking();

        btnLogout.setOnClickListener(v -> performLogout());

        btnCancelBooking.setOnClickListener(v -> performCancelActiveBooking());

        btnPayBooking.setOnClickListener(v -> {
            BookingResponse booking = bookingPrefs.getActiveBooking();
            if (booking != null) {
                Intent intent = new Intent(getContext(), PaymentActivity.class);
                intent.putExtra("booking_id", booking.id);
                intent.putExtra("total_price", (int) booking.finalAmount);
                startActivity(intent);
            }
        });

        btnStaffMode.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), StaffActivity.class));
        });

        btnDebugScreen.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), DebugActivity.class));
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        displayActiveBooking();
    }

    private void displayUserProfile() {
        tvName.setText(tokenManager.getUserName() != null ? tokenManager.getUserName() : "Khách Hàng");
        tvEmail.setText(tokenManager.getUserEmail() != null ? tokenManager.getUserEmail() : "");
        tvPhone.setText(tokenManager.getUserPhone() != null ? "SĐT: " + tokenManager.getUserPhone() : "");

        Integer roleId = tokenManager.getRoleId();
        if (roleId != null && (roleId == 1 || roleId == 3)) {
            btnStaffMode.setVisibility(View.VISIBLE);
        } else {
            btnStaffMode.setVisibility(View.GONE);
        }
    }

    private void displayActiveBooking() {
        BookingResponse booking = bookingPrefs.getActiveBooking();
        if (booking != null) {
            cardActiveBooking.setVisibility(View.VISIBLE);
            tvBookingCode.setText("Mã đặt vé: " + booking.bookingCode);
            tvBookingAmount.setText("Tổng tiền: " + (int) booking.finalAmount + " VNĐ");
            tvBookingStatus.setText("Trạng thái: " + booking.status);

            if ("CANCELLED".equals(booking.status) || "PAID".equals(booking.status) || "COMPLETED".equals(booking.status)) {
                btnPayBooking.setVisibility(View.GONE);
                btnCancelBooking.setVisibility(View.GONE);
            } else {
                btnPayBooking.setVisibility(View.VISIBLE);
                btnCancelBooking.setVisibility(View.VISIBLE);
            }
        } else {
            cardActiveBooking.setVisibility(View.GONE);
        }
    }

    private void performCancelActiveBooking() {
        BookingResponse booking = bookingPrefs.getActiveBooking();
        if (booking == null) return;

        progressDialog.show();
        bookingViewModel.cancelBooking(booking.id, tokenManager.getUserId()).observe(getViewLifecycleOwner(), response -> {
            progressDialog.dismiss();
            if (response != null && response.success) {
                Toast.makeText(getContext(), "Hủy đặt vé thành công!", Toast.LENGTH_SHORT).show();
                bookingPrefs.clearActiveBooking();
                displayActiveBooking();
            } else {
                Toast.makeText(getContext(), "Không thể hủy đặt vé. Vui lòng thử lại!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void performLogout() {
        String refreshToken = tokenManager.getRefreshToken();
        if (refreshToken != null) {
            authViewModel.logout(refreshToken).observe(getViewLifecycleOwner(), response -> {
                tokenManager.clearTokens();
                bookingPrefs.clearActiveBooking();
                Toast.makeText(getContext(), "Đã đăng xuất!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(getContext(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            });
        } else {
            tokenManager.clearTokens();
            bookingPrefs.clearActiveBooking();
            Intent intent = new Intent(getContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }
    }
}
