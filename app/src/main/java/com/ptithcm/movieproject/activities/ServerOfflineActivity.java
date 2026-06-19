package com.ptithcm.movieproject.activities;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ptithcm.movieproject.MainActivity;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.api.ApiClient;
import com.ptithcm.movieproject.api.MovieBookingApi;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ServerOfflineActivity extends AppCompatActivity {

    private ProgressBar progressBar;
    private Button btnRetry;
    private Button btnConfig;
    private TextView tvStatusDesc;
    private boolean isChecking = false;
    private static int retryCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Build fully custom, gorgeous dark themed offline UI programmatically
        // to prevent layout compilation issues or missing resource ID problems.
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(Color.parseColor("#0F111E"));
        mainLayout.setGravity(Gravity.CENTER);
        mainLayout.setPadding(64, 64, 64, 64);
        mainLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        ));

        // Subtitle Icon (using ticket if available, or fallback to beautiful stylized text block)
        ImageView warningIcon = new ImageView(this);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                (int) (120 * getResources().getDisplayMetrics().density),
                (int) (120 * getResources().getDisplayMetrics().density)
        );
        iconLp.bottomMargin = (int) (24 * getResources().getDisplayMetrics().density);
        warningIcon.setLayoutParams(iconLp);
        warningIcon.setAlpha(0.85f);
        try {
            warningIcon.setImageResource(R.drawable.ic_ticket);
        } catch (Exception e) {
            // Safe fallback
            warningIcon.setVisibility(View.GONE);
        }
        mainLayout.addView(warningIcon);

        boolean noInternet = getIntent().getBooleanExtra("no_internet", false);
        if (!isNetworkAvailable()) {
            noInternet = true;
        }

        // Title
        TextView tvTitle = new TextView(this);
        tvTitle.setText(noInternet ? "MẤT KẾT NỐI INTERNET" : "KẾT NỐI SERVER THẤT BẠI");
        tvTitle.setTextColor(Color.WHITE);
        tvTitle.setTextSize(22);
        tvTitle.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        tvTitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        titleLp.bottomMargin = (int) (12 * getResources().getDisplayMetrics().density);
        tvTitle.setLayoutParams(titleLp);
        mainLayout.addView(tvTitle);

        // English Secondary Title
        TextView tvSubTitle = new TextView(this);
        tvSubTitle.setText(noInternet ? "NO INTERNET CONNECTION" : "CONNECTION ERROR / SERVER OFFLINE");
        tvSubTitle.setTextColor(Color.parseColor("#E11D48"));
        tvSubTitle.setTextSize(14);
        tvSubTitle.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        tvSubTitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subtitleLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        subtitleLp.bottomMargin = (int) (16 * getResources().getDisplayMetrics().density);
        tvSubTitle.setLayoutParams(subtitleLp);
        mainLayout.addView(tvSubTitle);

        // Description
        tvStatusDesc = new TextView(this);
        tvStatusDesc.setText(noInternet ?
                "Ứng dụng CinePass yêu cầu kết nối Wifi hoặc 3G/4G/5G để có thể hoạt động. Vui lòng kiểm tra lại kết nối mạng trên thiết bị của bạn và bấm Thử lại." :
                "Ứng dụng CinePass chỉ hoạt động trực tuyến với cơ sở dữ liệu khi Server IntelliJ đang chạy. Vui lòng mở và chạy Backend Spring Boot / MySQL trước khi tiếp tục.");
        tvStatusDesc.setTextColor(Color.parseColor("#94A3B8"));
        tvStatusDesc.setTextSize(14);
        tvStatusDesc.setGravity(Gravity.CENTER);
        tvStatusDesc.setLineSpacing(0, 1.25f);
        LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        descLp.bottomMargin = (int) (32 * getResources().getDisplayMetrics().density);
        tvStatusDesc.setLayoutParams(descLp);
        mainLayout.addView(tvStatusDesc);

        // Progress Spinner
        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleLarge);
        progressBar.getIndeterminateDrawable().setColorFilter(Color.parseColor("#E11D48"), android.graphics.PorterDuff.Mode.SRC_IN);
        LinearLayout.LayoutParams progressLp = new LinearLayout.LayoutParams(
                (int) (48 * getResources().getDisplayMetrics().density),
                (int) (48 * getResources().getDisplayMetrics().density)
        );
        progressLp.bottomMargin = (int) (24 * getResources().getDisplayMetrics().density);
        progressBar.setLayoutParams(progressLp);
        progressBar.setVisibility(View.GONE);
        mainLayout.addView(progressBar);

        // Retry Connection Button
        btnRetry = new Button(this);
        btnRetry.setText("THỬ LẠI KẾT NỐI (RETRY)");
        btnRetry.setTextColor(Color.WHITE);
        btnRetry.setTypeface(Typeface.DEFAULT_BOLD);
        btnRetry.setBackgroundColor(Color.parseColor("#E11D48"));
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (int) (54 * getResources().getDisplayMetrics().density)
        );
        btnLp.bottomMargin = (int) (16 * getResources().getDisplayMetrics().density);
        btnRetry.setLayoutParams(btnLp);
        btnRetry.setOnClickListener(v -> {
            retryCount = 0;
            checkConnectionOnline();
        });
        mainLayout.addView(btnRetry);

        // Configure Server URL Button
        btnConfig = new Button(this, null, android.R.attr.buttonStyle);
        btnConfig.setText("CẤU HÌNH SERVER URL (SETTINGS)");
        btnConfig.setTextColor(Color.parseColor("#CBD5E0"));
        btnConfig.setBackgroundColor(Color.parseColor("#1B1D2C"));
        LinearLayout.LayoutParams configLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (int) (54 * getResources().getDisplayMetrics().density)
        );
        btnConfig.setLayoutParams(configLp);
        btnConfig.setOnClickListener(v -> showSettingsDialog());
        mainLayout.addView(btnConfig);

        ApiClient.initialize(getApplicationContext());
        setContentView(mainLayout);
        checkConnectionOnline();
    }

    private void checkConnectionOnline() {
        if (isChecking) return;

        if (retryCount >= 3) {
            isChecking = false;
            btnRetry.setEnabled(true);
            btnConfig.setEnabled(true);
            progressBar.setVisibility(View.GONE);
            tvStatusDesc.setText("Đã thử kết nối 3 lần thất bại.\nVui lòng khởi động backend server hoặc kiểm tra cấu hình.");
            new AlertDialog.Builder(this)
                    .setTitle("KẾT NỐI SERVER THẤT BẠI")
                    .setMessage("Ứng dụng không thể kết nối tới Server sau 3 lần thử. Vui lòng mở server IntelliJ/Spring Boot hoặc kiểm tra lại mạng trước khi thử lại.")
                    .setPositiveButton("Hủy", null)
                    .setNeutralButton("Đã hiểu", null)
                    .show();
            return;
        }

        retryCount++;
        isChecking = true;

        btnRetry.setEnabled(false);
        btnConfig.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        tvStatusDesc.setText("Đang kiểm tra kết nối tới Server...");

        if (!isNetworkAvailable()) {
            isChecking = false;
            btnRetry.setEnabled(true);
            btnConfig.setEnabled(true);
            progressBar.setVisibility(View.GONE);
            tvStatusDesc.setText("Mất kết nối mạng. Vui lòng bật Wi-Fi hoặc mạng di động để tiếp tục.");
            Toast.makeText(ServerOfflineActivity.this, "Không có kết nối Internet!", Toast.LENGTH_SHORT).show();
            return;
        }

        MovieBookingApi api = ApiClient.getInstance().getApi();
        if (api == null) {
            onCheckFailed("API Client is not initialized.");
            return;
        }

        // Lightweight check: query first page of now showing movies
        api.getMovies("NOW_SHOWING", 0, 1).enqueue(new Callback<ApiResponse<PagedResponseMovieResponseDTO>>() {
            @Override
            public void onResponse(Call<ApiResponse<PagedResponseMovieResponseDTO>> call, Response<ApiResponse<PagedResponseMovieResponseDTO>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    runOnUiThread(() -> {
                        Toast.makeText(ServerOfflineActivity.this, "Kết nối Server thành công!", Toast.LENGTH_SHORT).show();
                        isChecking = false;
                        retryCount = 0;
                        com.ptithcm.movieproject.MainActivity.isServerOnline = true;
                        Intent intent = new Intent(ServerOfflineActivity.this, MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    });
                } else {
                    onCheckFailed("HTTP Code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<PagedResponseMovieResponseDTO>> call, Throwable t) {
                onCheckFailed(t.getMessage());
            }
        });
    }

    private void onCheckFailed(String errorMsg) {
        runOnUiThread(() -> {
            isChecking = false;
            btnRetry.setEnabled(true);
            btnConfig.setEnabled(true);
            progressBar.setVisibility(View.GONE);
            tvStatusDesc.setText("Vẫn chưa thể kết nối đến máy chủ. Lỗi: " + errorMsg + "\nVui lòng chạy Spring Boot hoặc cập nhật địa chỉ Server URL trong Cấu hình.");
            Toast.makeText(ServerOfflineActivity.this, "Không thể kết nối Server!", Toast.LENGTH_SHORT).show();
        });
    }

    private void showSettingsDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        TextView labelUrl = new TextView(this);
        labelUrl.setText("Địa chỉ API Backend (Base URL):");
        labelUrl.setPadding(0, 10, 0, 10);
        layout.addView(labelUrl);

        EditText editUrl = new EditText(this);
        editUrl.setText(ApiClient.getBaseUrl());
        editUrl.setSingleLine(true);
        layout.addView(editUrl);

        new AlertDialog.Builder(this)
                .setTitle("CẤU HÌNH API")
                .setView(layout)
                .setPositiveButton("LƯU", (dialog, which) -> {
                    String newUrl = editUrl.getText().toString().trim();
                    if (!newUrl.isEmpty()) {
                        ApiClient.updateBaseUrl(ServerOfflineActivity.this, newUrl);
                        Toast.makeText(ServerOfflineActivity.this, "Đã lưu Base URL mới!", Toast.LENGTH_SHORT).show();
                        retryCount = 0;
                        checkConnectionOnline(); // auto check on update
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private boolean isNetworkAvailable() {
        android.net.ConnectivityManager cm = (android.net.ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        android.net.NetworkInfo activeNetworkInfo = cm.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }
}
