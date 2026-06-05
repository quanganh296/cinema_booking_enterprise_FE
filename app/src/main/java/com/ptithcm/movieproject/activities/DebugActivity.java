package com.ptithcm.movieproject.activities;

import android.content.Intent;
import com.ptithcm.movieproject.ActuatorApi;
import com.ptithcm.movieproject.ActuatorServiceClient;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.ptithcm.movieproject.databinding.ActivityDebugBinding; 
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DebugActivity extends AppCompatActivity {
    private ActivityDebugBinding binding;
    private ActuatorApi actuatorApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        binding = ActivityDebugBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Use standard ActuatorServiceClient available in the workspace
        ActuatorServiceClient serviceClient = new ActuatorServiceClient();
        actuatorApi = serviceClient.getApi();

        binding.btnRefreshHealth.setOnClickListener(v -> checkHealth());
        binding.btnOpenSwagger.setOnClickListener(v -> openSwaggerDocs());

        checkHealth();
    }

    private void checkHealth() {
        binding.tvHealthStatus.setText("Đang kết nối đến API...");
        actuatorApi.getHealth().enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String rawJson = response.body().string();
                        binding.tvHealthStatus.setText("Trạng thái: \n" + rawJson);
                    } catch (Exception e) {
                        binding.tvHealthStatus.setText("Lỗi parse kết quả!");
                    }
                } else {
                    binding.tvHealthStatus.setText("Backend Actuator phản hồi lỗi: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                binding.tvHealthStatus.setText("Không thể kết nối đến backend:\n" + t.getMessage());
            }
        });
    }

    private void openSwaggerDocs() {
        String url = "http://10.0.2.2:8080/api/v1/swagger-ui/index.html";
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Không thể mở trình duyệt: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
