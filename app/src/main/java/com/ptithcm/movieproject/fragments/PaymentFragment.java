package com.ptithcm.movieproject.fragments;

import android.graphics.Color;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ptithcm.movieproject.MainActivity;
import com.ptithcm.movieproject.databinding.FragmentPaymentBinding;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PaymentFragment extends Fragment {

    private FragmentPaymentBinding binding;
    private CountDownTimer paymentCountDownTimer = null;

    public PaymentFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPaymentBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.setVisibility(View.VISIBLE);
        MainActivity activity = (MainActivity) getActivity();
        if (activity == null) return;

        Bundle args = getArguments();
        String orderCode = args != null ? args.getString("order_code", "") : "";

        MainActivity.Ticket ticket = null;
        for (MainActivity.Ticket t : activity.getBookedTickets()) {
            if (t.orderCode.equalsIgnoreCase(orderCode)) {
                ticket = t;
                break;
            }
        }

        if (ticket == null) {
            Toast.makeText(getContext(), activity.isEnglishActive ? "Ticket order not found!" : "Không tìm thấy đơn hàng vé!", Toast.LENGTH_SHORT).show();
            activity.navigateTo(new TicketsFragment(), true);
            return;
        }

        final MainActivity.Ticket finalTicket = ticket;
        boolean isEnglish = activity.isEnglishActive;

        applyLanguage(isEnglish);

        // Populate fields
        DecimalFormat df = new DecimalFormat("#,###");
        binding.tvPaymentMovieTitle.setText(ticket.movieTitle.toUpperCase());
        binding.tvPaymentShowtime.setText((isEnglish ? "Showtime: " : "Suất chiếu: ") + ticket.showtime);
        binding.tvPaymentSeats.setText((isEnglish ? "Seats: " : "Ghế ngồi: ") + ticket.seats);
        binding.tvPaymentPopcorn.setText((isEnglish ? "Snacks & Drinks: " : "Đồ ăn/nước: ") + (ticket.subtotalFood > 0 ? (df.format(ticket.subtotalFood) + "đ") : (isEnglish ? "None" : "Không")));
        binding.tvPaymentBookingDate.setText((isEnglish ? "Booking Date: " : "Ngày đặt vé: ") + ticket.bookingDate);
        binding.tvPaymentTotalPrice.setText(df.format(ticket.total) + "đ");
        binding.tvPaymentBankMemo.setText("CP" + (ticket.orderCode != null ? ticket.orderCode.replace("CP-", "") : ""));

        // Overall payment deadline
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", new Locale("vi"));
            Date deadlineDate = new Date(ticket.bookingTimestamp + 10 * 60 * 1000);
            String deadlineStr = sdf.format(deadlineDate);
            binding.tvPaymentOverallDeadline.setText(isEnglish ? ("Payment Deadline (10 min): " + deadlineStr) : ("Hạn thanh toán vé (10 phút): " + deadlineStr));
        } catch (Exception e) {
            binding.tvPaymentOverallDeadline.setText(isEnglish ? "Payment Deadline: 10 minutes from booking" : "Hạn thanh toán vé: 10 phút kể từ khi đặt");
        }

        // Timer
        long timeElapsed = System.currentTimeMillis() - ticket.bookingTimestamp;
        long timeRemaining = (10 * 60 * 1000) - timeElapsed;
        if (timeRemaining <= 0) {
            Toast.makeText(getContext(), 
                isEnglish ? "Payment time has expired! Redirecting to My Tickets..." : "Đã hết giờ thanh toán! Đang chuyển hướng về mục Vé của tôi...", 
                Toast.LENGTH_LONG).show();
            activity.checkAndPruneExpiredTickets();
            activity.navigateTo(new TicketsFragment(), true);
            return;
        }

        binding.btnPaymentConfirmCta.setEnabled(true);
        binding.btnPaymentConfirmCta.setAlpha(1.0f);

        if (paymentCountDownTimer != null) {
            paymentCountDownTimer.cancel();
        }

        paymentCountDownTimer = new CountDownTimer(timeRemaining, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long minutes = (millisUntilFinished / 1000) / 60;
                long seconds = (millisUntilFinished / 1000) % 60;
                String tickStr = String.format(Locale.US, "%02d:%02d", minutes, seconds);
                if (binding != null) {
                    binding.tvPaymentQrCountdown.setText(tickStr);
                }
            }

            @Override
            public void onFinish() {
                if (binding != null) {
                    binding.tvPaymentQrCountdown.setText(isEnglish ? "00:00 (EXPIRED)" : "00:00 (HẾT HẠN)");
                    binding.btnPaymentConfirmCta.setEnabled(false);
                    binding.btnPaymentConfirmCta.setAlpha(0.5f);
                }
                Toast.makeText(getContext(), 
                    isEnglish ? "Payment time has expired! Redirecting to My Tickets..." : "Đã hết giờ thanh toán! Đang chuyển hướng về mục Vé của tôi...", 
                    Toast.LENGTH_LONG).show();
                
                activity.checkAndPruneExpiredTickets();
                activity.navigateTo(new TicketsFragment(), true);
            }
        };
        paymentCountDownTimer.start();

        // CTA Click
        binding.btnPaymentConfirmCta.setOnClickListener(v -> {
            if (paymentCountDownTimer != null) {
                paymentCountDownTimer.cancel();
            }

            // Mark as paid
            finalTicket.isPaid = true;
            activity.saveBookedTicketsToPrefs();
            activity.loadUserData();

            // Calculate points
            int ticketsBought = 1;
            if (finalTicket.seats != null && !finalTicket.seats.isEmpty()) {
                ticketsBought = finalTicket.seats.split(",").length;
            }
            int pointsEarned = ticketsBought * 10;

            MainActivity.User currUser = activity.getCurrentUser();
            if (currUser != null) {
                currUser.points += pointsEarned;
                activity.updateUserMembershipRank(currUser);
                activity.saveMockUsersToPrefs();
                activity.loadUserData();
            }

            // Sound chime
            try {
                Ringtone r = RingtoneManager.getRingtone(getContext(),
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION));
                if (r != null) {
                    r.play();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            Toast.makeText(getContext(), isEnglish ? "NOTIFICATION: Order " + finalTicket.orderCode + " paid successfully!" : "THÔNG BÁO: Đơn hàng " + finalTicket.orderCode + " đã thanh toán xuất sắc!", Toast.LENGTH_LONG).show();

            String dialogMsg;
            if (isEnglish) {
                dialogMsg = "Thank you! Order " + finalTicket.orderCode + " has been successfully paid online via QR code.\n"
                    + (currUser != null ? ("You earned +" + pointsEarned + " CP loyalty points! (Current points: " + currUser.points + " CP, Rank: " + currUser.rank + ")\n\n") : "\n")
                    + "■ Movie: " + finalTicket.movieTitle + "\n"
                    + "■ Showtime: " + finalTicket.showtime + "\n"
                    + "■ Seats: " + finalTicket.seats + "\n"
                    + "■ Status: TICKET CONFIRMED\n\n"
                    + "Your entrance QR ticket has been activated in My Tickets.";
            } else {
                dialogMsg = "Cảm ơn quý khách! Đơn hàng " + finalTicket.orderCode + " đã được thanh toán trực tuyến qua mã QR thành công.\n"
                    + (currUser != null ? ("Bạn tích lũy thêm +" + pointsEarned + " điểm CP! (Tổng điểm hiện tại: " + currUser.points + " CP, Hạng: " + currUser.rank + ")\n\n") : "\n")
                    + "■ Phim: " + finalTicket.movieTitle + "\n"
                    + "■ Suất chiếu: " + finalTicket.showtime + "\n"
                    + "■ Số ghế: " + finalTicket.seats + "\n"
                    + "■ Trạng thái: ĐÃ XÁC NHẬN VÉ\n\n"
                    + "Mã vé QR vào phòng chiếu đã được kích hoạt thành công trong phần lịch sử vé của bạn.";
            }

            new com.google.android.material.dialog.MaterialAlertDialogBuilder(getContext())
                .setTitle(isEnglish ? "PAYMENT SUCCESSFUL 🎉" : "THANH TOÁN THÀNH CÔNG 🎉")
                .setMessage(dialogMsg)
                .setPositiveButton(isEnglish ? "View My Tickets" : "Xem vé của tôi", (dialog, which) -> {
                    activity.navigateTo(new TicketsFragment(), true);
                    activity.updateBottomNavigationFocus(activity.binding.navBtnTickets);
                })
                .setCancelable(false)
                .show();
        });

        binding.btnPaymentBack.setOnClickListener(v -> {
            if (paymentCountDownTimer != null) {
                paymentCountDownTimer.cancel();
            }
            activity.navigateTo(new TicketsFragment(), true);
            activity.updateBottomNavigationFocus(activity.binding.navBtnTickets);
        });
    }

    private void applyLanguage(boolean isEnglish) {
        binding.tvPaymentHeaderTitle.setText(isEnglish ? "QR PAYMENT GATEWAY" : "CỔNG THANH TOÁN QR");
        binding.btnPaymentConfirmCta.setText(isEnglish ? "CONFIRM BANK TRANSFER COMPLETED" : "XÁC NHẬN ĐÃ CHUYỂN KHOẢN THÀNH CÔNG");
    }

    @Override
    public void onDestroyView() {
        if (paymentCountDownTimer != null) {
            paymentCountDownTimer.cancel();
        }
        super.onDestroyView();
        binding = null;
    }
}
