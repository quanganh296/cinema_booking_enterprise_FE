package com.ptithcm.movieproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SelectSeatActivity extends AppCompatActivity {
    private Button btnConfirm;
    private TextView tvTotal;
    private int selectedCount = 0;
    private final int PRICE_PER_SEAT = 80000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_seat);

        btnConfirm = findViewById(R.id.btnConfirmSeat);
        tvTotal = findViewById(R.id.tvTotalSeat);

        // Giả lập chọn ghế (trong thực tế sẽ dùng RecyclerView hoặc GridView)
        selectedCount = 2;
        updateUI();

        btnConfirm.setOnClickListener(v -> {
            Intent intent = new Intent(SelectSeatActivity.this, PaymentActivity.class);
            intent.putExtra("total_price", selectedCount * PRICE_PER_SEAT);
            startActivity(intent);
        });
    }

    private void updateUI() {
        tvTotal.setText("Tổng cộng: " + (selectedCount * PRICE_PER_SEAT) + " VNĐ");
    }
}
