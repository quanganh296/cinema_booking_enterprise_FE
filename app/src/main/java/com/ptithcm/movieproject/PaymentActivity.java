package com.ptithcm.movieproject;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class PaymentActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        TextView tvAmount = findViewById(R.id.tvAmount);
        Button btnPay = findViewById(R.id.btnPay);

        int totalPrice = getIntent().getIntExtra("total_price", 0);
        tvAmount.setText(totalPrice + " VNĐ");

        btnPay.setOnClickListener(v -> {
            Toast.makeText(this, "Thanh toán thành công!", Toast.LENGTH_LONG).show();
            finishAffinity(); // Đóng tất cả và về màn hình chính (giả lập)
        });
    }
}
