package com.ptithcm.movieproject.activities;

import android.app.ProgressDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.lifecycle.ViewModelProvider;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.storage.TokenManager;
import com.ptithcm.movieproject.viewmodels.StaffViewModel;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StaffActivity extends AppCompatActivity {
    private EditText etQrToken;
    private Button btnSubmitCheckIn;
    private CardView cardResult;
    private LinearLayout llResultContainer;
    private ImageView ivResultIcon;
    private TextView tvResultTitle;
    private TextView tvResultDesc;

    private StaffViewModel staffViewModel;
    private TokenManager tokenManager;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff);

        tokenManager = TokenManager.getInstance(this);
        Integer roleId = tokenManager.getRoleId();

        // Enforce staff/admin role check
        if (roleId == null || (roleId != 1 && roleId != 3)) {
            Toast.makeText(this, "Bạn không có quyền truy cập chức năng này!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        etQrToken = findViewById(R.id.etQrToken);
        btnSubmitCheckIn = findViewById(R.id.btnSubmitCheckIn);
        cardResult = findViewById(R.id.cardResult);
        llResultContainer = findViewById(R.id.llResultContainer);
        ivResultIcon = findViewById(R.id.ivResultIcon);
        tvResultTitle = findViewById(R.id.tvResultTitle);
        tvResultDesc = findViewById(R.id.tvResultDesc);

        staffViewModel = new ViewModelProvider(this).get(StaffViewModel.class);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Đang check-in vé...");
        progressDialog.setCancelable(false);

        btnSubmitCheckIn.setOnClickListener(v -> performCheckIn());
    }

    private void performCheckIn() {
        String qrToken = etQrToken.getText().toString().trim();
        if (qrToken.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mã vé / QR Token!", Toast.LENGTH_SHORT).show();
            return;
        }

        Long staffId = tokenManager.getUserId();
        if (staffId == null) {
            Toast.makeText(this, "Phiên làm việc đã hết hạn. Vui lòng đăng nhập lại!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        progressDialog.show();
        staffViewModel.checkInTicket(qrToken, staffId).observe(this, res -> {
            progressDialog.dismiss();
            cardResult.setVisibility(View.VISIBLE);

            if (res != null && res.success) {
                // Success UI styling
                llResultContainer.setBackgroundColor(Color.parseColor("#E8F5E9")); // Light green
                tvResultTitle.setText("CHECK-IN THÀNH CÔNG");
                tvResultTitle.setTextColor(Color.parseColor("#2E7D32")); // Dark green

                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss dd/MM/yyyy", Locale.getDefault());
                String timeStr = sdf.format(new Date());
                tvResultDesc.setText("Vé hợp lệ!\nMã vé: " + qrToken + "\nCheck-in lúc: " + timeStr);
                ivResultIcon.setImageResource(android.R.drawable.presence_online); // Green dot/icon
            } else {
                // Failure UI styling
                llResultContainer.setBackgroundColor(Color.parseColor("#FFEBEE")); // Light red
                tvResultTitle.setText("CHECK-IN THẤT BẠI");
                tvResultTitle.setTextColor(Color.parseColor("#C62828")); // Dark red

                String errMsg = res != null && res.message != null ? res.message : "Mã vé không hợp lệ hoặc lỗi kết nối!";
                tvResultDesc.setText(errMsg);
                ivResultIcon.setImageResource(android.R.drawable.presence_busy); // Red dot/icon
            }
        });
    }
}
