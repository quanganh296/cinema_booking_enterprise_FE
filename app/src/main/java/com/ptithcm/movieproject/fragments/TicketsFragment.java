package com.ptithcm.movieproject.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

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
                    tvBadge.setText(activity.isEnglishActive ? "PAID" : "ĐÃ thanh toán");
                    tvBadge.setTextColor(Color.parseColor("#10B981"));
                    tvBadge.setTextSize(10);
                    tvBadge.setTypeface(null, android.graphics.Typeface.BOLD);
                    tvBadge.setPadding(16, 8, 16, 8);
                    badgeCard.addView(tvBadge);
                    badgeCard.setCardBackgroundColor(Color.parseColor("#1A2D2A"));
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

                    // QR Code Image Holder
                    MaterialCardView qrImageCard = new MaterialCardView(getContext());
                    LinearLayout.LayoutParams qrCardLp = new LinearLayout.LayoutParams(250, 250);
                    qrCardLp.gravity = android.view.Gravity.CENTER_HORIZONTAL;
                    qrCardLp.setMargins(0, 24, 0, 12);
                    qrImageCard.setLayoutParams(qrCardLp);
                    qrImageCard.setRadius(16.0f);
                    qrImageCard.setStrokeWidth(0);
                    qrImageCard.setCardBackgroundColor(Color.WHITE);

                    android.widget.ImageView ivQrCode = new android.widget.ImageView(getContext());
                    ivQrCode.setPadding(12, 12, 12, 12);
                    ivQrCode.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);

                    // Dynamic QR drawable check ('qr' / 'QR' -> fallback to 'ic_qr_code')
                    int qrResId = getResources().getIdentifier("qr", "drawable", activity.getPackageName());
                    if (qrResId == 0) {
                        qrResId = getResources().getIdentifier("QR", "drawable", activity.getPackageName());
                    }
                    if (qrResId != 0) {
                        ivQrCode.setImageResource(qrResId);
                    } else {
                        ivQrCode.setImageResource(R.drawable.ic_qr_code);
                    }
                    qrImageCard.addView(ivQrCode);
                    cardInner.addView(qrImageCard);

                    // Scan instruction
                    TextView tvScan = new TextView(getContext());
                    tvScan.setText(activity.isEnglishActive ? "SCAN THIS CODE AT THE DOOR" : "QUÉT MÃ TẠI CỬA VÀO PHÒNG CHIẾU");
                    tvScan.setTextColor(Color.parseColor("#10B981"));
                    tvScan.setTextSize(11);
                    tvScan.setTypeface(null, android.graphics.Typeface.BOLD);
                    tvScan.setGravity(android.view.Gravity.CENTER);
                    LinearLayout.LayoutParams scanLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    scanLp.setMargins(0, 24, 0, 0);
                    tvScan.setLayoutParams(scanLp);
                    cardInner.addView(tvScan);

                    ticketCard.addView(cardInner);
                    listContainer.addView(ticketCard);
                }
            }
        }
    }
}
