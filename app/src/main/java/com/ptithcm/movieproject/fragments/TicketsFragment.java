package com.ptithcm.movieproject.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.ptithcm.movieproject.MainActivity;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.models.Ticket;

import java.util.ArrayList;
import java.util.List;

public class TicketsFragment extends Fragment {

    private MainActivity activity;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        activity = (MainActivity) getActivity();
        if (activity != null) {
            View view = activity.getTabTicketsView();
            if (view != null) {
                if (view.getParent() != null) {
                    ((ViewGroup) view.getParent()).removeView(view);
                }
                return view;
            }
        }
        return new View(getContext());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.setVisibility(View.VISIBLE);
        activity = (MainActivity) getActivity();
        if (activity == null && view.getContext() instanceof MainActivity) {
            activity = (MainActivity) view.getContext();
        }
        if (activity == null) return;

        View panelGuest = view.findViewById(R.id.panel_ticket_guest);
        View panelEmpty = view.findViewById(R.id.panel_ticket_empty);
        View panelList = view.findViewById(R.id.panel_ticket_list);

        if (activity.currentUser == null) {
            if (panelGuest != null) panelGuest.setVisibility(View.VISIBLE);
            if (panelEmpty != null) panelEmpty.setVisibility(View.GONE);
            if (panelList != null) panelList.setVisibility(View.GONE);

            TextView tvTicketsGuestTitle = view.findViewById(R.id.tv_tickets_guest_title);
            TextView tvTicketsGuestMsg = view.findViewById(R.id.tv_tickets_guest_msg);
            Button btnTicketsGuestLogin = view.findViewById(R.id.btn_tickets_guest_login);

            if (tvTicketsGuestTitle != null) {
                tvTicketsGuestTitle.setText(activity.isEnglishActive ? "Transaction History" : "Lịch sử giao dịch");
            }
            if (tvTicketsGuestMsg != null) {
                tvTicketsGuestMsg.setText(activity.isEnglishActive ? 
                    "You are not logged in. Please log in to view your purchased tickets, manage order history, and receive QR codes." : 
                    "Bạn chưa đăng nhập. Vui lòng đăng nhập tài khoản của bạn để xem vé đã mua, quản lý lịch sử đặt vé và nhận thông tin QR code phòng chiếu.");
            }
            if (btnTicketsGuestLogin != null) {
                btnTicketsGuestLogin.setText(activity.isEnglishActive ? "LOG IN NOW" : "ĐĂNG NHẬP NGAY");
                btnTicketsGuestLogin.setOnClickListener(v -> {
                    activity.loginRedirectFragment = this;
                    activity.binding.layoutAppContent.setVisibility(View.GONE);
                    activity.binding.layoutLogin.setVisibility(View.VISIBLE);
                    activity.binding.layoutRegister.setVisibility(View.GONE);
                });
            }
            return;
        }

        // Logged in
        if (panelGuest != null) panelGuest.setVisibility(View.GONE);

        List<Ticket> userTickets = new ArrayList<>();
        for (Ticket t : activity.bookedTickets) {
            if (t.userEmail != null && t.userEmail.equalsIgnoreCase(activity.currentUser.email)) {
                userTickets.add(t);
            }
        }

        if (userTickets.isEmpty()) {
            if (panelEmpty != null) {
                panelEmpty.setVisibility(View.VISIBLE);
                if (panelEmpty instanceof ViewGroup && ((ViewGroup) panelEmpty).getChildCount() > 0) {
                    View child = ((ViewGroup) panelEmpty).getChildAt(0);
                    if (child instanceof TextView) {
                        ((TextView) child).setText(activity.isEnglishActive ? "You haven't booked any tickets yet" : "Bạn chưa đặt vé nào");
                    }
                }
            }
            if (panelList != null) panelList.setVisibility(View.GONE);
        } else {
            if (panelEmpty != null) panelEmpty.setVisibility(View.GONE);
            if (panelList != null) panelList.setVisibility(View.VISIBLE);

            LinearLayout listContainer = view.findViewById(R.id.layout_tickets_list_container);
            if (listContainer != null) {
                listContainer.removeAllViews();

                // Section header
                TextView headerTv = new TextView(getContext());
                headerTv.setText(activity.isEnglishActive ? "MY ELECTRONIC TICKETS" : "VÉ ĐIỆN TỬ CỦA TÔI");
                headerTv.setTextColor(Color.WHITE);
                headerTv.setTextSize(18);
                headerTv.setTypeface(null, android.graphics.Typeface.BOLD);
                LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                headerLp.setMargins(0, 0, 0, 24);
                headerTv.setLayoutParams(headerLp);
                listContainer.addView(headerTv);

                java.text.DecimalFormat df = new java.text.DecimalFormat("#,###đ");

                for (Ticket t : userTickets) {
                    MaterialCardView ticketCard = new MaterialCardView(getContext());
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    lp.setMargins(0, 0, 0, 24);
                    ticketCard.setLayoutParams(lp);
                    ticketCard.setCardBackgroundColor(Color.parseColor("#131520"));
                    ticketCard.setRadius(28.0f);
                    ticketCard.setStrokeWidth(0);

                    LinearLayout cardInner = new LinearLayout(getContext());
                    cardInner.setOrientation(LinearLayout.VERTICAL);
                    cardInner.setPadding(32, 24, 32, 24);

                    // Title & Badge row
                    android.widget.RelativeLayout row1 = new android.widget.RelativeLayout(getContext());
                    row1.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

                    TextView tvTitle = new TextView(getContext());
                    tvTitle.setText(t.movieTitle);
                    tvTitle.setTextColor(Color.WHITE);
                    tvTitle.setTextSize(18);
                    tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
                    android.widget.RelativeLayout.LayoutParams titleLp = new android.widget.RelativeLayout.LayoutParams(
                        android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT, android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT);
                    titleLp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_START);
                    titleLp.addRule(android.widget.RelativeLayout.LEFT_OF, 999);
                    tvTitle.setLayoutParams(titleLp);
                    row1.addView(tvTitle);

                    MaterialCardView badgeCard = new MaterialCardView(getContext());
                    badgeCard.setId(999);
                    badgeCard.setRadius(8.0f);
                    badgeCard.setStrokeWidth(0);
                    badgeCard.setCardElevation(0);
                    android.widget.RelativeLayout.LayoutParams bLp = new android.widget.RelativeLayout.LayoutParams(
                        android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT, android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT);
                    bLp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_END);
                    badgeCard.setLayoutParams(bLp);

                    TextView tvBadge = new TextView(getContext());
                    tvBadge.setTextSize(10);
                    tvBadge.setTypeface(null, android.graphics.Typeface.BOLD);
                    tvBadge.setPadding(16, 8, 16, 8);
                    
                    if (t.isPaid) {
                        tvBadge.setText(activity.isEnglishActive ? "PAID" : "ĐÃ THANH TOÁN");
                        tvBadge.setTextColor(Color.parseColor("#10B981"));
                        badgeCard.setCardBackgroundColor(Color.parseColor("#1A2D2A"));
                    } else {
                        tvBadge.setText(activity.isEnglishActive ? "UNPAID (TAP TO PAY)" : "CHƯA THANH TOÁN (ẤN ĐỂ THANH TOÁN)");
                        tvBadge.setTextColor(Color.parseColor("#F59E0B"));
                        badgeCard.setCardBackgroundColor(Color.parseColor("#2D251A"));
                    }
                    badgeCard.addView(tvBadge);
                    row1.addView(badgeCard);

                    cardInner.addView(row1);

                    // Add content details
                    TextView tvShowtimeInfo = new TextView(getContext());
                    tvShowtimeInfo.setText((activity.isEnglishActive ? "Showtime: " : "Lịch chiếu: ") + t.showtime);
                    tvShowtimeInfo.setTextColor(Color.parseColor("#CBD5E0"));
                    tvShowtimeInfo.setTextSize(13);
                    LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    infoLp.setMargins(0, 16, 0, 0);
                    tvShowtimeInfo.setLayoutParams(infoLp);
                    cardInner.addView(tvShowtimeInfo);

                    TextView tvSeatsInfo = new TextView(getContext());
                    tvSeatsInfo.setText((activity.isEnglishActive ? "Seats: " : "Vị trí ghế: ") + t.seats);
                    tvSeatsInfo.setTextColor(Color.parseColor("#D946EF"));
                    tvSeatsInfo.setTextSize(14);
                    tvSeatsInfo.setTypeface(null, android.graphics.Typeface.BOLD);
                    LinearLayout.LayoutParams seatsLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    seatsLp.setMargins(0, 8, 0, 0);
                    tvSeatsInfo.setLayoutParams(seatsLp);
                    cardInner.addView(tvSeatsInfo);

                    TextView tvPriceInfo = new TextView(getContext());
                    tvPriceInfo.setText((activity.isEnglishActive ? "Total Amount: " : "Tổng tiền: ") + df.format(t.total));
                    tvPriceInfo.setTextColor(Color.parseColor("#F59E0B"));
                    tvPriceInfo.setTextSize(14);
                    tvPriceInfo.setTypeface(null, android.graphics.Typeface.BOLD);
                    LinearLayout.LayoutParams priceLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    priceLp.setMargins(0, 8, 0, 0);
                    tvPriceInfo.setLayoutParams(priceLp);
                    cardInner.addView(tvPriceInfo);

                    // Order code
                    TextView tvCode = new TextView(getContext());
                    tvCode.setText((activity.isEnglishActive ? "Order Code: " : "Mã đơn vé: ") + t.orderCode);
                    tvCode.setTextColor(Color.parseColor("#718096"));
                    tvCode.setTextSize(12);
                    LinearLayout.LayoutParams codeLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    codeLp.setMargins(0, 16, 0, 0);
                    tvCode.setLayoutParams(codeLp);
                    cardInner.addView(tvCode);

                    // Countdown text for unpaid ticket
                    if (!t.isPaid) {
                        TextView tvCountdown = new TextView(getContext());
                        tvCountdown.setTag("countdown_" + t.orderCode);
                        tvCountdown.setTextSize(13);
                        tvCountdown.setTextColor(Color.parseColor("#EF4444"));
                        tvCountdown.setTypeface(null, android.graphics.Typeface.BOLD);
                        
                        LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                        countLp.setMargins(0, 16, 0, 0);
                        tvCountdown.setLayoutParams(countLp);
                        
                        long elapsed = System.currentTimeMillis() - t.bookingTimestamp;
                        long remaining = (10 * 60 * 1000) - elapsed;
                        if (remaining > 0) {
                            long mins = (remaining / 1000) / 60;
                            long secs = (remaining / 1000) % 60;
                            tvCountdown.setText((activity.isEnglishActive ? "Time remaining: " : "Thời gian thanh toán còn lại: ") + String.format(java.util.Locale.US, "%02d:%02d", mins, secs));
                        } else {
                            tvCountdown.setText(activity.isEnglishActive ? "Expired" : "Đã hết hạn/Bị hủy");
                        }
                        
                        cardInner.addView(tvCountdown);

                        // Card click to resume payment
                        ticketCard.setOnClickListener(v -> {
                            long now = System.currentTimeMillis();
                            long tRemaining = (10 * 60 * 1000) - (now - t.bookingTimestamp);
                            if (tRemaining <= 0) {
                                Toast.makeText(getContext(), activity.isEnglishActive ? "This payment session has expired." : "Phiên thanh toán này đã hết hạn.", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            activity.binding.layoutAppContent.setVisibility(View.GONE);
                            activity.resumePaymentFlow(t);
                        });
                    }

                    // Click paid ticket to view details + QR
                    if (t.isPaid) {
                        ticketCard.setOnClickListener(v -> showTicketDetailDialog(t));
                    }

                    ticketCard.addView(cardInner);
                    listContainer.addView(ticketCard);
                }
            }
        }
    }

    private void showTicketDetailDialog(Ticket t) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(getContext());
        android.widget.LinearLayout layout = new android.widget.LinearLayout(getContext());
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(48, 32, 48, 32);

        float density = getResources().getDisplayMetrics().density;

        // Ticket info
        String[] lines = {
            (activity.isEnglishActive ? "Movie" : "Phim") + ": " + t.movieTitle,
            (activity.isEnglishActive ? "Showtime" : "Suất chiếu") + ": " + t.showtime,
            (activity.isEnglishActive ? "Seats" : "Ghế") + ": " + t.seats,
            (activity.isEnglishActive ? "Total" : "Tổng tiền") + ": " + new java.text.DecimalFormat("#,###đ").format(t.total),
            (activity.isEnglishActive ? "Order Code" : "Mã đơn") + ": " + t.orderCode,
        };
        for (String line : lines) {
            TextView tv = new TextView(getContext());
            tv.setText(line);
            tv.setTextColor(Color.parseColor("#E2E8F0"));
            tv.setTextSize(14);
            tv.setPadding(0, 0, 0, 8);
            layout.addView(tv);
        }

        // Divider
        View divider = new View(getContext());
        divider.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, (int)(1 * density)));
        divider.setBackgroundColor(Color.parseColor("#334155"));
        divider.setPadding(0, 8, 0, 8);
        layout.addView(divider);

        // QR Code
        ImageView ivQr = new ImageView(getContext());
        int qrSize = (int)(280 * density);
        ivQr.setLayoutParams(new LinearLayout.LayoutParams(qrSize, qrSize));
        ivQr.setPadding(0, 16, 0, 16);

        String qrContent = "CINEPASS:" + t.orderCode + "|" + t.movieTitle + "|" + t.seats;
        android.graphics.Bitmap qrBitmap = com.ptithcm.movieproject.utils.QrGenerator.generateQRCodeBitmap(qrContent, qrSize, qrSize);
        if (qrBitmap != null) {
            ivQr.setImageBitmap(qrBitmap);
        }
        layout.addView(ivQr);

        builder.setView(layout);
        builder.setPositiveButton(activity.isEnglishActive ? "SAVE QR" : "LƯU QR", (d, w) -> {
            if (qrBitmap != null && activity != null) {
                activity.saveQrBitmapToGallery(qrBitmap);
            }
        });
        builder.setNegativeButton(activity.isEnglishActive ? "CLOSE" : "ĐÓNG", null);
        builder.show();
    }

    private final android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable countdownRunnable = null;

    @Override
    public void onStart() {
        super.onStart();
        startCountdownTimer();
    }

    @Override
    public void onStop() {
        super.onStop();
        stopCountdownTimer();
    }

    private void startCountdownTimer() {
        if (countdownRunnable != null) return;
        countdownRunnable = new Runnable() {
            @Override
            public void run() {
                updateAllCountdowns();
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(countdownRunnable);
    }

    private void stopCountdownTimer() {
        if (countdownRunnable != null) {
            handler.removeCallbacks(countdownRunnable);
            countdownRunnable = null;
        }
    }

    private void updateAllCountdowns() {
        if (activity == null || getView() == null) return;
        LinearLayout listContainer = getView().findViewById(R.id.layout_tickets_list_container);
        if (listContainer == null) return;
        
        long now = System.currentTimeMillis();
        for (Ticket t : activity.bookedTickets) {
            if (!t.isPaid) {
                TextView tv = listContainer.findViewWithTag("countdown_" + t.orderCode);
                if (tv != null) {
                    long elapsed = now - t.bookingTimestamp;
                    long remaining = (10 * 60 * 1000) - elapsed;
                    if (remaining > 0) {
                        long mins = (remaining / 1000) / 60;
                        long secs = (remaining / 1000) % 60;
                        tv.setText((activity.isEnglishActive ? "Time remaining: " : "Thời gian thanh toán còn lại: ") + String.format(java.util.Locale.US, "%02d:%02d", mins, secs));
                    } else {
                        tv.setText(activity.isEnglishActive ? "Expired" : "Đã hết hạn/Bị hủy");
                        tv.setTextColor(Color.parseColor("#EF4444"));
                    }
                }
            }
        }
    }
}
