package com.ptithcm.movieproject.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.api.ActuatorApi;
import com.ptithcm.movieproject.api.ApiClient;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DebugActivity extends AppCompatActivity {
    private TextView tvHealthStatus;
    private Button btnRefreshHealth;
    private Button btnOpenSwagger;
    private ActuatorApi actuatorApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_debug);

        tvHealthStatus = findViewById(R.id.tvHealthStatus);
        btnRefreshHealth = findViewById(R.id.btnRefreshHealth);
        btnOpenSwagger = findViewById(R.id.btnOpenSwagger);

        actuatorApi = ApiClient.getClient(this).create(ActuatorApi.class);

        btnRefreshHealth.setOnClickListener(v -> checkHealth());
        btnOpenSwagger.setOnClickListener(v -> openSwaggerDocs());

        checkHealth();
    }

    private void checkHealth() {
        tvHealthStatus.setText("Đang kết nối đến API...");
        actuatorApi.getHealth().enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String rawJson = response.body().string();
                        tvHealthStatus.setText("Trạng thái: \n" + rawJson);
                    } catch (Exception e) {
                        tvHealthStatus.setText("Lỗi parse kết quả!");
                    }
                } else {
                    tvHealthStatus.setText("Backend Actuator phản hồi lỗi: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                tvHealthStatus.setText("Không thể kết nối đến backend:\n" + t.getMessage());
            }
        });
    }

    private void openSwaggerDocs() {
        // Dev URL for Swagger on the Emulator
        String url = "http://10.0.2.2:8080/api/v1/swagger-ui/index.html";
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Không thể mở trình duyệt: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
