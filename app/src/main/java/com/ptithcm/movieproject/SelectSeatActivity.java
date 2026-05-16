package com.ptithcm.movieproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class SelectSeatActivity extends AppCompatActivity {

    Button btnPayment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_seat);

        btnPayment = findViewById(R.id.btnPayment);

        btnPayment.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            SelectSeatActivity.this,
                            PaymentActivity.class
                    );

            startActivity(intent);

        });
    }
}