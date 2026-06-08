package com.ptithcm.movieproject.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ptithcm.movieproject.MainActivity;
import com.ptithcm.movieproject.R;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.ptithcm.movieproject.databinding.FragmentTicketsBinding;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TicketsFragment extends Fragment {

    private FragmentTicketsBinding binding;
    private int ticketCurrentPage = 0;
    private final List<TextView> activeTimerTextViews = new ArrayList<>();
    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            updateBadgeTimers();
            timerHandler.postDelayed(this, 1000);
        }
    };

    public TicketsFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTicketsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.setVisibility(View.VISIBLE);
        MainActivity activity = (MainActivity) getActivity();
        if (activity == null) return;

        if (activity.getCurrentUser() == null) {
            activity.loginRedirectFragment = this;
            activity.navigateTo(new LoginFragment(), true);
            return;
        }

        renderTickets(activity);
        timerHandler.postDelayed(timerRunnable, 1000);
    }

    private void renderTickets(MainActivity activity) {
        binding.panelTicketGuest.setVisibility(View.GONE);
        binding.panelTicketEmpty.setVisibility(View.GONE);
        binding.panelTicketList.setVisibility(View.GONE);
        activeTimerTextViews.clear();

        MainActivity.User currentUser = activity.getCurrentUser();
        List<MainActivity.Ticket> userTickets = new ArrayList<>();
        if (currentUser != null) {
            for (MainActivity.Ticket t : activity.getBookedTickets()) {
                if (t.userEmail != null && t.userEmail.equalsIgnoreCase(currentUser.email)) {
                    userTickets.add(t);
                }
            }
        }

        boolean isEnglish = activity.isEnglishActive;

        if (currentUser == null) {
            // Case A: Not logged in
            binding.panelTicketGuest.setVisibility(View.VISIBLE);
            
            // Inflate some login redirect layout if needed inside guest panel or show text
            if (binding.panelTicketGuest instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) binding.panelTicketGuest;
                vg.removeAllViews();
                
                TextView prompt = new TextView(getContext());
                prompt.setText(isEnglish ? "Please log in to view your tickets." : "Vui lòng đăng nhập để xem lịch sử vé của bạn.");
                prompt.setTextColor(Color.parseColor("#718096"));
                prompt.setTextSize(15);
                prompt.setTypeface(null, android.graphics.Typeface.BOLD);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT
                );
                lp.gravity = android.view.Gravity.CENTER;
                prompt.setLayoutParams(lp);
                vg.addView(prompt);
            }
        } else if (userTickets.isEmpty()) {
            // Case B: Logged in, empty history
            binding.panelTicketEmpty.setVisibility(View.VISIBLE);
            TextView emptyTv = binding.panelTicketEmpty.findViewById(R.id.tv_booking_screen_visualizer); // just find the text view in panel_ticket_empty
            // Wait, let's look at fragment_tickets.xml. The text view inside panel_ticket_empty doesn't have an ID, but it is the only child.
            // Let's set the text on the child.
            if (binding.panelTicketEmpty.getChildCount() > 0 && binding.panelTicketEmpty.getChildAt(0) instanceof TextView) {
                TextView tv = (TextView) binding.panelTicketEmpty.getChildAt(0);
                tv.setText(isEnglish ? "You have not booked any tickets yet" : "Bạn chưa đặt vé nào");
            }
        } else {
            // Case C: Logged in and tickets placed successfully
            binding.panelTicketList.setVisibility(View.VISIBLE);
            
            LinearLayout listContainer = binding.layoutTicketsListContainer;
            listContainer.removeAllViews();
            
            // 1. Add static Title
            TextView titleHeader = new TextView(getContext());
            titleHeader.setText(isEnglish ? "MY DIGITAL TICKETS" : "VÉ ĐIỆN TỬ CỦA TÔI");
            titleHeader.setTextColor(Color.WHITE);
            titleHeader.setTextSize(18);
            titleHeader.setTypeface(null, android.graphics.Typeface.BOLD);
            titleHeader.setPadding(0, 0, 0, 4);
            listContainer.addView(titleHeader);
            
            // 2. Add ticket count summary
            TextView subtitleHeader = new TextView(getContext());
            subtitleHeader.setText(isEnglish ? ("Total tickets booked: " + userTickets.size()) : ("Số lượng vé đã đặt: " + userTickets.size()));
            subtitleHeader.setTextColor(Color.parseColor("#A0AEC0"));
            subtitleHeader.setTextSize(13);
            subtitleHeader.setPadding(0, 0, 0, 20);
            listContainer.addView(subtitleHeader);

            List<MainActivity.Ticket> reversedTickets = new ArrayList<>();
            for (int i = userTickets.size() - 1; i >= 0; i--) {
                reversedTickets.add(userTickets.get(i));
            }

            final int TICKETS_PER_PAGE = 6;
            int totalItems = reversedTickets.size();
            int totalPages = (int) Math.ceil((double) totalItems / TICKETS_PER_PAGE);
            if (totalPages == 0) totalPages = 1;

            if (ticketCurrentPage >= totalPages) {
                ticketCurrentPage = totalPages - 1;
            }
            if (ticketCurrentPage < 0) {
                ticketCurrentPage = 0;
            }

            int start = ticketCurrentPage * TICKETS_PER_PAGE;
            int end = Math.min(start + TICKETS_PER_PAGE, totalItems);

            DecimalFormat df = new DecimalFormat("#,###");
            float density = getResources().getDisplayMetrics().density;

            // 3. Render each ticket card
            for (int i = start; i < end; i++) {
                final MainActivity.Ticket ticket = reversedTickets.get(i);
                
                MaterialCardView card = new MaterialCardView(getContext());
                LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                cardLp.setMargins(0, 0, 0, 20);
                card.setLayoutParams(cardLp);
                card.setCardBackgroundColor(Color.parseColor("#131520"));
                card.setCardElevation(0);
                card.setRadius(28.0f);
                card.setStrokeWidth(0);
                
                LinearLayout cardInner = new LinearLayout(getContext());
                cardInner.setOrientation(LinearLayout.VERTICAL);
                cardInner.setPadding(24, 24, 24, 24);

                LinearLayout rowLayout = new LinearLayout(getContext());
                rowLayout.setOrientation(LinearLayout.HORIZONTAL);
                rowLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);

                // Left Poster Column
                MaterialCardView posterCard = new MaterialCardView(getContext());
                LinearLayout.LayoutParams cardLlp = new LinearLayout.LayoutParams((int)(60 * density), (int)(75 * density));
                cardLlp.setMargins(0, 0, 20, 0);
                posterCard.setLayoutParams(cardLlp);
                posterCard.setRadius(8 * density);
                posterCard.setStrokeWidth(0);
                posterCard.setCardElevation(0);

                FrameLayout posterBg = new FrameLayout(getContext());
                posterBg.setBackgroundColor(Color.parseColor("#1B1D2C"));

                ImageView posterIv = new ImageView(getContext());
                posterIv.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
                posterIv.setScaleType(ImageView.ScaleType.CENTER_CROP);

                String cachedUrl = activity.getMovieDbHelper().getResolvedUrlByTitle(ticket.movieTitle);
                if (cachedUrl != null && !cachedUrl.isEmpty()) {
                    com.bumptech.glide.Glide.with(this)
                        .load(cachedUrl)
                        .placeholder(R.drawable.ic_ticket)
                        .error(R.drawable.ic_ticket)
                        .into(posterIv);
                } else {
                    String origUrl = activity.getMovieDbHelper().getOriginalUrlByTitle(ticket.movieTitle);
                    if (origUrl != null && (origUrl.endsWith(".jpg") || origUrl.endsWith(".png") || origUrl.contains("vcdn.cloud") || origUrl.contains("/cache/"))) {
                        com.bumptech.glide.Glide.with(this)
                            .load(origUrl)
                            .placeholder(R.drawable.ic_ticket)
                            .error(R.drawable.ic_ticket)
                            .into(posterIv);
                    } else {
                        posterIv.setImageResource(R.drawable.ic_ticket);
                        posterIv.setColorFilter(Color.WHITE);
                        posterIv.setPadding(16, 16, 16, 16);
                    }
                }

                posterBg.addView(posterIv);
                posterCard.addView(posterBg);
                rowLayout.addView(posterCard);

                // Right text column
                LinearLayout textContainer = new LinearLayout(getContext());
                textContainer.setOrientation(LinearLayout.VERTICAL);
                textContainer.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

                // Title and Status Badge Row
                LinearLayout titleRow = new LinearLayout(getContext());
                titleRow.setOrientation(LinearLayout.HORIZONTAL);
                titleRow.setGravity(android.view.Gravity.CENTER_VERTICAL);

                TextView titleTv = new TextView(getContext());
                titleTv.setText(ticket.movieTitle);
                titleTv.setTextColor(Color.WHITE);
                titleTv.setTextSize(15);
                titleTv.setTypeface(null, android.graphics.Typeface.BOLD);
                LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
                titleTv.setLayoutParams(tLp);
                titleRow.addView(titleTv);

                TextView badgeTv = new TextView(getContext());
                badgeTv.setTextSize(10);
                badgeTv.setTypeface(null, android.graphics.Typeface.BOLD);
                badgeTv.setPadding(10, 4, 10, 4);

                if (ticket.isPaid) {
                    badgeTv.setText(isEnglish ? "PAID" : "ĐÃ THANH TOÁN");
                    badgeTv.setTextColor(Color.parseColor("#10B981"));
                    badgeTv.setBackgroundColor(Color.parseColor("#1A10B981"));
                } else {
                    badgeTv.setTag(ticket);
                    activeTimerTextViews.add(badgeTv);
                    
                    long elapsed = System.currentTimeMillis() - ticket.bookingTimestamp;
                    long left = (10 * 60 * 1000) - elapsed;
                    if (left < 0) left = 0;
                    long min = (left / 1000) / 60;
                    long sec = (left / 1000) % 60;
                    badgeTv.setText((isEnglish ? "WAITING PAYMENT (" : "CHỜ THANH TOÁN (") + String.format(Locale.US, "%02d:%02d", min, sec) + ")");
                    badgeTv.setTextColor(Color.parseColor("#F59E0B"));
                    badgeTv.setBackgroundColor(Color.parseColor("#1AF59E0B"));
                }
                titleRow.addView(badgeTv);
                textContainer.addView(titleRow);

                // Showtime Text
                TextView timeTv = new TextView(getContext());
                timeTv.setText((isEnglish ? "Showtime: " : "Lịch chiếu: ") + ticket.showtime);
                timeTv.setTextColor(Color.parseColor("#CBD5E0"));
                timeTv.setTextSize(13);
                timeTv.setPadding(0, 10, 0, 4);
                textContainer.addView(timeTv);

                // Seats Text
                TextView seatsTv = new TextView(getContext());
                seatsTv.setText((isEnglish ? "Seats: " : "Vị trí ghế: ") + ticket.seats);
                seatsTv.setTextColor(Color.parseColor("#CBD5E0"));
                seatsTv.setTextSize(13);
                seatsTv.setPadding(0, 0, 0, 4);
                textContainer.addView(seatsTv);

                // Total Price Text
                TextView priceTv = new TextView(getContext());
                priceTv.setText((isEnglish ? "Total cost: " : "Tổng tiền: ") + df.format(ticket.total) + "đ");
                priceTv.setTextColor(Color.parseColor("#E11D48"));
                priceTv.setTextSize(13);
                priceTv.setTypeface(null, android.graphics.Typeface.BOLD);
                priceTv.setPadding(0, 0, 0, 4);
                textContainer.addView(priceTv);

                rowLayout.addView(textContainer);
                cardInner.addView(rowLayout);

                // Divider line
                View divider = new View(getContext());
                LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 2);
                divLp.setMargins(0, 16, 0, 0);
                divider.setLayoutParams(divLp);
                divider.setBackgroundColor(Color.parseColor("#2E303A"));
                cardInner.addView(divider);

                // Footer hint
                TextView footerHint = new TextView(getContext());
                footerHint.setText(ticket.isPaid ? 
                    (isEnglish ? "TAP TO VIEW DETAILS & TICKET QR" : "ẤN ĐỂ XEM CHI TIẾT & MÃ VÉ QR") : 
                    (isEnglish ? "TAP TO PROCESS PAYMENT NOW" : "ẤN ĐỂ THANH TOÁN NGAY"));
                footerHint.setTextColor(Color.parseColor("#718096"));
                footerHint.setTextSize(11);
                footerHint.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
                footerHint.setPadding(0, 12, 0, 0);
                cardInner.addView(footerHint);
                
                card.addView(cardInner);
                
                // Click action
                card.setOnClickListener(v -> {
                    if (!ticket.isPaid) {
                        PaymentFragment payFrag = new PaymentFragment();
                        Bundle args = new Bundle();
                        args.putString("order_code", ticket.orderCode);
                        payFrag.setArguments(args);
                        activity.navigateTo(payFrag, false);
                    } else {
                        showTicketDetailsDialog(activity, ticket);
                    }
                });
                
                listContainer.addView(card);
            }

            // Pagination layout
            if (totalPages > 1) {
                LinearLayout paginationLayout = new LinearLayout(getContext());
                paginationLayout.setOrientation(LinearLayout.HORIZONTAL);
                paginationLayout.setGravity(android.view.Gravity.CENTER);
                paginationLayout.setPadding(0, 24, 0, 24);

                Button prevBtn = new Button(getContext());
                prevBtn.setText(isEnglish ? "Prev" : "Trang trước");
                prevBtn.setTransformationMethod(null);
                prevBtn.setTextColor(Color.WHITE);
                prevBtn.setBackgroundColor(Color.parseColor("#1B1D2C"));
                prevBtn.setTextSize(12);
                prevBtn.setEnabled(ticketCurrentPage > 0);
                prevBtn.setAlpha(ticketCurrentPage > 0 ? 1.0f : 0.4f);

                TextView pageIndicatorText = new TextView(getContext());
                pageIndicatorText.setTextColor(Color.WHITE);
                pageIndicatorText.setTextSize(14);
                pageIndicatorText.setTypeface(null, android.graphics.Typeface.BOLD);
                pageIndicatorText.setPadding(32, 0, 32, 0);
                pageIndicatorText.setText((isEnglish ? "Page " : "Trang ") + (ticketCurrentPage + 1) + " / " + totalPages);

                Button nextBtn = new Button(getContext());
                nextBtn.setText(isEnglish ? "Next" : "Trang tiếp");
                nextBtn.setTransformationMethod(null);
                nextBtn.setTextColor(Color.WHITE);
                nextBtn.setBackgroundColor(Color.parseColor("#1B1D2C"));
                nextBtn.setTextSize(12);
                nextBtn.setEnabled(ticketCurrentPage < totalPages - 1);
                nextBtn.setAlpha(ticketCurrentPage < totalPages - 1 ? 1.0f : 0.4f);

                prevBtn.setOnClickListener(v -> {
                    ticketCurrentPage--;
                    renderTickets(activity);
                });

                nextBtn.setOnClickListener(v -> {
                    ticketCurrentPage++;
                    renderTickets(activity);
                });

                paginationLayout.addView(prevBtn);
                paginationLayout.addView(pageIndicatorText);
                paginationLayout.addView(nextBtn);
                listContainer.addView(paginationLayout);
            }
        }
    }

    private void updateBadgeTimers() {
        MainActivity activity = (MainActivity) getActivity();
        if (activity == null) return;
        boolean isEnglish = activity.isEnglishActive;

        boolean expiredFound = false;

        for (TextView badgeTv : activeTimerTextViews) {
            MainActivity.Ticket ticket = (MainActivity.Ticket) badgeTv.getTag();
            if (ticket != null) {
                long elapsed = System.currentTimeMillis() - ticket.bookingTimestamp;
                long left = (10 * 60 * 1000) - elapsed;
                if (left <= 0) {
                    left = 0;
                    expiredFound = true;
                }
                long min = (left / 1000) / 60;
                long sec = (left / 1000) % 60;
                badgeTv.setText((isEnglish ? "WAITING PAYMENT (" : "CHỜ THANH TOÁN (") + String.format(Locale.US, "%02d:%02d", min, sec) + ")");
            }
        }

        if (expiredFound) {
            activity.checkAndPruneExpiredTickets();
            renderTickets(activity);
        }
    }

    private void showTicketDetailsDialog(MainActivity activity, MainActivity.Ticket ticket) {
        DecimalFormat df = new DecimalFormat("#,###");
        boolean isEnglish = activity.isEnglishActive;

        LinearLayout qrLayout = new LinearLayout(getContext());
        qrLayout.setOrientation(LinearLayout.VERTICAL);
        qrLayout.setGravity(android.view.Gravity.CENTER);
        qrLayout.setPadding(32, 32, 32, 32);
        
        TextView topInfo = new TextView(getContext());
        topInfo.setText(isEnglish ? "CINEPASS PREMIUM TICKET" : "CINEBOOKING PREMIUM TICKET");
        topInfo.setTextColor(Color.parseColor("#E11D48"));
        topInfo.setTextSize(14);
        topInfo.setTypeface(null, android.graphics.Typeface.BOLD);
        topInfo.setGravity(android.view.Gravity.CENTER);
        topInfo.setPadding(0, 0, 0, 16);
        qrLayout.addView(topInfo);
        
        MaterialCardView qrCodeCard = new MaterialCardView(getContext());
        float density = getResources().getDisplayMetrics().density;
        LinearLayout.LayoutParams qrLp = new LinearLayout.LayoutParams((int) (160 * density), (int) (160 * density));
        qrCodeCard.setLayoutParams(qrLp);
        qrCodeCard.setCardBackgroundColor(Color.WHITE);
        qrCodeCard.setRadius(12.0f);
        qrCodeCard.setStrokeWidth(0);
        
        LinearLayout qInner = new LinearLayout(getContext());
        qInner.setOrientation(LinearLayout.VERTICAL);
        qInner.setGravity(android.view.Gravity.CENTER);
        
        TextView qTxt = new TextView(getContext());
        qTxt.setText("┌─────────┐\n│  █▀▀█   │\n│  █▅▅█   │\n│  ▀▅▅▀   │\n└─────────┘\n" + ticket.orderCode);
        qTxt.setTextColor(Color.BLACK);
        qTxt.setTextSize(16);
        qTxt.setGravity(android.view.Gravity.CENTER);
        qInner.addView(qTxt);
        
        qrCodeCard.addView(qInner);
        qrLayout.addView(qrCodeCard);
        
        TextView detailsTv = new TextView(getContext());
        detailsTv.setText(isEnglish ? 
            ("\n■ Movie: " + ticket.movieTitle + "\n■ Showtime: " + ticket.showtime + "\n■ Seats: " + ticket.seats + "\n■ Total cost: " + df.format(ticket.total) + "đ\n■ Order code: " + ticket.orderCode + "\n\nSCAN CODE AT CINEMA ROOM ENTRANCE") :
            ("\n■ Phim: " + ticket.movieTitle + "\n■ Suất chiếu: " + ticket.showtime + "\n■ Vị trí ghế: " + ticket.seats + "\n■ Tổng tiền: " + df.format(ticket.total) + "đ\n■ Mã đơn: " + ticket.orderCode + "\n\nQUÉT MÃ TẠI CỬA VÀO PHÒNG CHIẾU RẠP"));
        detailsTv.setTextColor(Color.WHITE);
        detailsTv.setTextSize(13);
        detailsTv.setGravity(android.view.Gravity.CENTER);
        qrLayout.addView(detailsTv);
        
        new MaterialAlertDialogBuilder(getContext())
            .setTitle(isEnglish ? "PAID TICKET DETAILS" : "CHI TIẾT VÉ ĐÃ THANH TOÁN")
            .setView(qrLayout)
            .setPositiveButton(isEnglish ? "Close" : "Đóng", null)
            .show();
    }

    @Override
    public void onDestroyView() {
        timerHandler.removeCallbacks(timerRunnable);
        super.onDestroyView();
        binding = null;
    }
}
