package com.ptithcm.movieproject.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ptithcm.movieproject.MainActivity;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.databinding.FragmentBookingBinding;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

public class BookingFragment extends Fragment {

    private FragmentBookingBinding binding;
    private final List<String> selectedSeatsList = new ArrayList<>();
    private final Set<String> preBookedSeats = new HashSet<>(Arrays.asList("A5", "A6", "C3", "C4", "C5", "F6", "F7", "H2", "H3", "J10", "J11"));

    private final double popcornPrice = 85000.0;

    public BookingFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBookingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.setVisibility(View.VISIBLE);
        MainActivity activity = (MainActivity) getActivity();
        if (activity == null) return;

        Bundle args = getArguments();
        String movieTitle = args != null ? args.getString("movie_title", "") : activity.bookingMovieTitle;
        String showtime = args != null ? args.getString("showtime", "") : activity.bookingShowtime;

        applyLanguage(activity.isEnglishActive);

        binding.tvBookingMovieTitle.setText((activity.isEnglishActive ? "BOOKING: " : "ĐẶT VÉ: ") + movieTitle.toUpperCase());

        // Reset snacks & vouchers
        binding.cbAddPopcorn.setChecked(false);
        binding.etBookingVoucher.setText("");

        // Generate grid
        generateSeatGrid(activity);
        recalculatePricing(activity);

        // Listeners
        binding.cbAddPopcorn.setOnCheckedChangeListener((buttonView, isChecked) -> recalculatePricing(activity));
        binding.etBookingVoucher.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                recalculatePricing(activity);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.btnBookingBack.setOnClickListener(v -> {
            ShowtimeSelectionFragment showtimeFrag = new ShowtimeSelectionFragment();
            Bundle b = new Bundle();
            b.putString("movie_title", movieTitle);
            showtimeFrag.setArguments(b);
            activity.navigateTo(showtimeFrag, false);
        });

        binding.btnBookingCustomBack.setOnClickListener(v -> binding.btnBookingBack.performClick());

        binding.btnBookingConfirmUnpaid.setOnClickListener(v -> submitTicketBooking(activity, movieTitle, showtime));
    }

    private void generateSeatGrid(MainActivity activity) {
        binding.tableSeatGrid.removeAllViews();
        selectedSeatsList.clear();
        updateChosenSeatsLabel(activity);

        char[] rowLetters = {'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L'};
        int columns = 11;
        float scale = getResources().getDisplayMetrics().density;
        int sizeInPx = (int) (32 * scale + 0.5f);

        for (char rowLetter : rowLetters) {
            TableRow row = new TableRow(getContext());
            row.setLayoutParams(new TableLayout.LayoutParams(
                TableLayout.LayoutParams.WRAP_CONTENT,
                TableLayout.LayoutParams.WRAP_CONTENT
            ));

            // Left label
            TextView leftLabel = new TextView(getContext());
            leftLabel.setText(String.valueOf(rowLetter));
            leftLabel.setTextColor(Color.parseColor("#718096"));
            leftLabel.setTextSize(12);
            leftLabel.setGravity(android.view.Gravity.CENTER);
            leftLabel.setPadding(8, 8, 16, 8);
            row.addView(leftLabel);

            for (int col = 1; col <= columns; col++) {
                final String seatId = "" + rowLetter + col;

                // Path aisles
                if (col == 3 || col == 10) {
                    View aisle = new View(getContext());
                    aisle.setLayoutParams(new TableRow.LayoutParams(16, TableRow.LayoutParams.MATCH_PARENT));
                    row.addView(aisle);
                }

                CheckBox cb = new CheckBox(getContext());
                TableRow.LayoutParams lp = new TableRow.LayoutParams(sizeInPx, sizeInPx);
                lp.setMargins(4, 4, 4, 4);
                cb.setLayoutParams(lp);
                cb.setText(String.valueOf(col));
                cb.setTextColor(Color.WHITE);
                cb.setTextSize(10);
                cb.setGravity(android.view.Gravity.CENTER);
                cb.setButtonDrawable(null);
                cb.setPadding(0, 0, 0, 0);

                boolean isPreBooked = preBookedSeats.contains(seatId);
                if (isPreBooked) {
                    cb.setEnabled(false);
                    cb.setAlpha(0.6f);
                    cb.setBackgroundColor(Color.parseColor("#EF4444"));
                    cb.setText("X");
                } else {
                    if (rowLetter == 'A' || rowLetter == 'B' || rowLetter == 'C') {
                        cb.setBackgroundColor(Color.parseColor("#374151"));
                    } else if (rowLetter == 'J' || rowLetter == 'K' || rowLetter == 'L') {
                        cb.setBackgroundColor(Color.parseColor("#991B1B"));
                    } else {
                        cb.setBackgroundColor(Color.parseColor("#D97706"));
                    }
                }

                cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (isChecked) {
                        selectedSeatsList.add(seatId);
                        cb.setBackgroundColor(Color.parseColor("#3B82F6"));
                    } else {
                        selectedSeatsList.remove(seatId);
                        if (rowLetter == 'A' || rowLetter == 'B' || rowLetter == 'C') {
                            cb.setBackgroundColor(Color.parseColor("#374151"));
                        } else if (rowLetter == 'J' || rowLetter == 'K' || rowLetter == 'L') {
                            cb.setBackgroundColor(Color.parseColor("#991B1B"));
                        } else {
                            cb.setBackgroundColor(Color.parseColor("#D97706"));
                        }
                    }
                    updateChosenSeatsLabel(activity);
                    recalculatePricing(activity);
                });

                row.addView(cb);
            }

            // Right label
            TextView rightLabel = new TextView(getContext());
            rightLabel.setText(String.valueOf(rowLetter));
            rightLabel.setTextColor(Color.parseColor("#718096"));
            rightLabel.setTextSize(12);
            rightLabel.setGravity(android.view.Gravity.CENTER);
            rightLabel.setPadding(16, 8, 8, 8);
            row.addView(rightLabel);

            binding.tableSeatGrid.addView(row);
        }
    }

    private void updateChosenSeatsLabel(MainActivity activity) {
        boolean hasSeats = !selectedSeatsList.isEmpty();
        binding.btnBookingConfirmUnpaid.setEnabled(hasSeats);
        binding.btnBookingConfirmUnpaid.setAlpha(hasSeats ? 1.0f : 0.5f);

        if (selectedSeatsList.isEmpty()) {
            binding.tvBookingChosenSeatsLabel.setText(activity.isEnglishActive ? "Chosen Seats: None" : "Ghế đã chọn: Chưa chọn");
        } else {
            StringBuilder sb = new StringBuilder(activity.isEnglishActive ? "Chosen Seats: " : "Ghế đã chọn: ");
            for (int i = 0; i < selectedSeatsList.size(); i++) {
                sb.append(selectedSeatsList.get(i));
                if (i < selectedSeatsList.size() - 1) {
                    sb.append(", ");
                }
            }
            binding.tvBookingChosenSeatsLabel.setText(sb.toString());
        }
    }

    private void recalculatePricing(MainActivity activity) {
        double ticketTotal = 0.0;
        for (String seatId : selectedSeatsList) {
            char rowLetter = seatId.charAt(0);
            if (rowLetter == 'A' || rowLetter == 'B' || rowLetter == 'C') {
                ticketTotal += 60000.0;
            } else if (rowLetter == 'J' || rowLetter == 'K' || rowLetter == 'L') {
                ticketTotal += 120000.0;
            } else {
                ticketTotal += 85000.0;
            }
        }

        double concessionTotal = binding.cbAddPopcorn.isChecked() ? popcornPrice : 0.0;
        String voucher = binding.etBookingVoucher.getText().toString().trim();
        double discountAmount = 0.0;
        if (voucher.equalsIgnoreCase("CINEPASS10") && ticketTotal > 0) {
            discountAmount = ticketTotal * 0.10;
        }

        double grandTotal = ticketTotal + concessionTotal - discountAmount;
        if (grandTotal < 0) grandTotal = 0.0;

        DecimalFormat df = new DecimalFormat("#,###");
        boolean isEnglish = activity.isEnglishActive;

        binding.tvBillSeatTotals.setText(isEnglish ? 
            ("Seats & Tickets: " + (ticketTotal == 0 ? "0đ" : df.format(ticketTotal) + "đ (" + selectedSeatsList.size() + " seats)")) :
            ("Ghế và vé: " + (ticketTotal == 0 ? "0đ" : df.format(ticketTotal) + "đ (" + selectedSeatsList.size() + " ghế)")));

        binding.tvBillConcessionTotals.setText(isEnglish ? 
            ("Snacks & Drinks: " + (concessionTotal == 0 ? "0đ" : df.format(concessionTotal) + "đ")) :
            ("Đồ ăn/nước: " + (concessionTotal == 0 ? "0đ" : df.format(concessionTotal) + "đ")));

        binding.tvBillDiscount.setText(isEnglish ? 
            ("Discount: " + (discountAmount == 0 ? "0đ" : "-" + df.format(discountAmount) + "đ")) :
            ("Giảm giá: " + (discountAmount == 0 ? "0đ" : "-" + df.format(discountAmount) + "đ")));

        binding.tvBillGrandTotal.setText(df.format(grandTotal) + "đ");
    }

    private void submitTicketBooking(MainActivity activity, String movieTitle, String showtime) {
        if (activity.getCurrentUser() == null) {
            activity.isBookingPending = true;
            activity.bookingMovieTitle = movieTitle;
            activity.bookingShowtime = showtime;
            Toast.makeText(getContext(), activity.isEnglishActive ? "Please login to proceed with booking!" : "Vui lòng đăng nhập để tiến hành đặt vé!", Toast.LENGTH_SHORT).show();
            activity.navigateTo(new LoginFragment(), false);
            return;
        }

        if (selectedSeatsList.isEmpty()) {
            Toast.makeText(getContext(), activity.isEnglishActive ? "Please select at least one seat!" : "Vui lòng chọn ít nhất một ghế ngồi!", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder seatsStr = new StringBuilder();
        for (int i = 0; i < selectedSeatsList.size(); i++) {
            seatsStr.append(selectedSeatsList.get(i));
            if (i < selectedSeatsList.size() - 1) seatsStr.append(", ");
        }

        double ticketCost = 0.0;
        for (String seatId : selectedSeatsList) {
            char rowLetter = seatId.charAt(0);
            if (rowLetter == 'A' || rowLetter == 'B' || rowLetter == 'C') {
                ticketCost += 60000.0;
            } else if (rowLetter == 'J' || rowLetter == 'K' || rowLetter == 'L') {
                ticketCost += 120000.0;
            } else {
                ticketCost += 85000.0;
            }
        }

        double foodCost = binding.cbAddPopcorn.isChecked() ? popcornPrice : 0.0;
        double promoDiscount = 0.0;
        if (binding.etBookingVoucher.getText().toString().trim().equalsIgnoreCase("CINEPASS10")) {
            promoDiscount = ticketCost * 0.10;
        }

        double grandTotal = ticketCost + foodCost - promoDiscount;
        if (grandTotal < 0) grandTotal = 0.0;

        int randomId = new Random().nextInt(90000) + 10000;
        String finalOrderCode = "CP-" + randomId;

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", new Locale("vi"));
        String bookingDateStr = sdf.format(new Date());

        MainActivity.Ticket entry = new MainActivity.Ticket(
            activity.getCurrentUser().email,
            movieTitle,
            showtime,
            seatsStr.toString(),
            finalOrderCode,
            false,
            ticketCost,
            foodCost,
            promoDiscount,
            grandTotal,
            bookingDateStr
        );

        activity.addBookedTicket(entry);
        activity.saveBookedTicketsToPrefs();
        activity.loadUserData();

        Toast.makeText(getContext(), activity.isEnglishActive ? "Booking created successfully! Please complete payment." : "Đơn đặt vé thành công! Vui lòng hoàn tất thanh toán.", Toast.LENGTH_LONG).show();

        TicketsFragment ticketsFrag = new TicketsFragment();
        activity.navigateTo(ticketsFrag, true);
        activity.updateBottomNavigationFocus(activity.binding.navBtnTickets);
    }

    private void applyLanguage(boolean isEnglish) {
        binding.tvBookingMovieTitle.setText(isEnglish ? "BOOKING SCREEN" : "MÀN HÌNH ĐẶT VÉ");
        binding.tvBookingScreenVisualizer.setText(isEnglish ? "MOVIE SCREEN" : "MÀN CHIẾU PHIM");
        binding.tvBookingChosenSeatsLabel.setText(isEnglish ? "Chosen Seats: None" : "Ghế đã chọn: Chưa chọn");
        binding.tvConcessionTitle.setText(isEnglish ? "Sweet Popcorn & Drink Combo x2" : "Combo bắp ngọt & nước ngọt x2");
        binding.cbAddPopcorn.setText(isEnglish ? "Add Concession" : "Thêm bỏng nước");
        binding.tilBookingVoucher.setHint(isEnglish ? "Discount Voucher (e.g. CINEPASS10)" : "Voucher giảm giá (VD: CINEPASS10)");
        binding.btnBookingCustomBack.setText(isEnglish ? "Go Back" : "Quay lại");
        binding.btnBookingConfirmUnpaid.setText(isEnglish ? "Pay Now" : "Thanh toán");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
