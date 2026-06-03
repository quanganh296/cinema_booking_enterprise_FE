package com.ptithcm.movieproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.ptithcm.movieproject.adapters.SeatAdapter;
import com.ptithcm.movieproject.models.Seat;
import java.util.ArrayList;
import java.util.List;

public class SelectSeatActivity extends AppCompatActivity {
    private Button btnConfirm;
    private TextView tvTotal;
    private RecyclerView rvSeats;
    private SeatAdapter seatAdapter;
    private List<Seat> seatList;
    private int finalPrice = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_seat);

        btnConfirm = findViewById(R.id.btnConfirmSeat);
        tvTotal = findViewById(R.id.tvTotalSeat);
        rvSeats = findViewById(R.id.rvSeats);

        // Tạo dữ liệu danh sách 40 ghế giả định (Hàng A đến E, mỗi hàng 8 ghế)
        seatList = new ArrayList<>();
        String[] rows = {"A", "B", "C", "D", "E"};
        long idCounter = 1;
        for (String row : rows) {
            for (int i = 1; i <= 8; i++) {
                Seat seat = new Seat();
                // Sử dụng Reflection hoặc tạo constructor/setters trong Seat.java nếu cần thiết.
                // Ở đây giả định gán dữ liệu qua logic cấu trúc cơ bản
                seat.setStatus(Seat.SeatStatus.AVAILABLE);
                if (i == 4 || i == 5) seat.setStatus(Seat.SeatStatus.BOOKED); // Giả lập vài ghế đã mua
                seatList.add(seat);
            }
        }

        // Đặt lưới hiển thị chia đều thành 8 cột ghế một hàng
        rvSeats.setLayoutManager(new GridLayoutManager(this, 8));

        seatAdapter = new SeatAdapter(seatList, (selectedSeats, totalAmount) -> {
            finalPrice = (int) totalAmount;
            tvTotal.setText("Tổng cộng: " + finalPrice + " VNĐ");
        });
        rvSeats.setAdapter(seatAdapter);

        // Khởi tạo hiển thị ban đầu
        tvTotal.setText("Tổng cộng: 0 VNĐ");

        btnConfirm.setOnClickListener(v -> {
            if (finalPrice <= 0) {
                Toast.makeText(this, "Vui lòng chọn ít nhất 1 vị trí ghế!", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(SelectSeatActivity.this, PaymentActivity.class);
            intent.putExtra("total_price", finalPrice);
            startActivity(intent);
        });
    }
}