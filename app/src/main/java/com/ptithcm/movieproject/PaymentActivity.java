package com.ptithcm.movieproject;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.ptithcm.movieproject.response.BookingResponse;
import com.ptithcm.movieproject.storage.BookingPreferences;
import com.ptithcm.movieproject.viewmodels.PaymentViewModel;

public class PaymentActivity extends AppCompatActivity {
    private TextView tvAmount;
    private Button btnPay;
    private Button btnSimulateWebhook;

    private Long bookingId;
    private int totalPrice = 0;
    private String paymentUrl;
    private String transactionCode;

    private PaymentViewModel paymentViewModel;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        bookingId = getIntent().getLongExtra("booking_id", -1L);
        totalPrice = getIntent().getIntExtra("total_price", 0);

        if (bookingId == -1L) {
            Toast.makeText(this, "Không tìm thấy thông tin đơn hàng!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvAmount = findViewById(R.id.tvAmount);
        btnPay = findViewById(R.id.btnPay);
        btnSimulateWebhook = findViewById(R.id.btnSimulateWebhook);

        tvAmount.setText(String.format("%,d VNĐ", totalPrice));

        paymentViewModel = new ViewModelProvider(this).get(PaymentViewModel.class);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Đang khởi tạo thanh toán...");
        progressDialog.setCancelable(false);

        // Show simulate webhook button in development flavor only
        if (BuildConfig.FLAVOR.equals("dev")) {
            btnSimulateWebhook.setVisibility(View.VISIBLE);
        } else {
            btnSimulateWebhook.setVisibility(View.GONE);
        }

        // Step 1: Initiate payment and fetch VNPay URL
        initiatePaymentFlow();

        btnPay.setOnClickListener(v -> {
            if (paymentUrl != null && !paymentUrl.isEmpty()) {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(paymentUrl));
                startActivity(browserIntent);
            } else {
                Toast.makeText(this, "URL thanh toán chưa được khởi tạo. Vui lòng đợi!", Toast.LENGTH_SHORT).show();
            }
        });

        btnSimulateWebhook.setOnClickListener(v -> simulatePaymentSuccess());
    }

    private void initiatePaymentFlow() {
        progressDialog.show();
        paymentViewModel.initiatePayment(bookingId).observe(this, res -> {
            progressDialog.dismiss();
            if (res != null && res.success && res.data != null) {
                paymentUrl = res.data;
                transactionCode = extractTransactionCode(paymentUrl);
            } else {
                Toast.makeText(this, "Khởi tạo thanh toán thất bại!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String extractTransactionCode(String url) {
        if (url == null) return null;
        String key = "transactionCode=";
        int idx = url.indexOf(key);
        if (idx != -1) {
            return url.substring(idx + key.length());
        }
        return null;
    }

    private void simulatePaymentSuccess() {
        if (transactionCode == null || transactionCode.isEmpty()) {
            Toast.makeText(this, "Không tìm thấy mã giao dịch. Vui lòng khởi tạo lại thanh toán!", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog.setMessage("Đang giả lập kết quả thanh toán...");
        progressDialog.show();

        paymentViewModel.simulateWebhook(transactionCode, "00").observe(this, res -> {
            progressDialog.dismiss();
            if (res != null && res.success) {
                // Update local booking status to PAID
                BookingResponse booking = BookingPreferences.getInstance(this).getActiveBooking();
                if (booking != null && booking.id.equals(bookingId)) {
                    booking.status = "PAID";
                    BookingPreferences.getInstance(this).saveActiveBooking(booking);
                }

                Toast.makeText(this, "Thanh toán thành công qua giả lập!", Toast.LENGTH_LONG).show();

                // Go back to main screen
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Giả lập thanh toán thất bại. Vui lòng kiểm tra log backend!", Toast.LENGTH_LONG).show();
            }
        });
    }
}
