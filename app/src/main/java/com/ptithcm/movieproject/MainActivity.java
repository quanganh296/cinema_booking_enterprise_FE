package com.ptithcm.movieproject;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.TableLayout;
import android.widget.TableRow;
import androidx.appcompat.app.AppCompatActivity;

import com.ptithcm.movieproject.databinding.ActivityMainBinding;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    // Member model models
    public static class User {
        public String name;
        public String email;
        public String phone;
        public int points;
        public String rank;
        public String password;

        public User(String name, String email, String phone, String password) {
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.password = password;
            this.points = 120; // Default loyalty points
            this.rank = "Thành viên Vàng";
        }
    }

    public static class Ticket {
        public String movieTitle;
        public String showtime;
        public String seats;
        public String orderCode;
        public boolean isPaid;
        public double subtotalTicket;
        public double subtotalFood;
        public double discount;
        public double total;

        public Ticket(String movieTitle, String showtime, String seats, String orderCode, boolean isPaid,
                      double subtotalTicket, double subtotalFood, double discount, double total) {
            this.movieTitle = movieTitle;
            this.showtime = showtime;
            this.seats = seats;
            this.orderCode = orderCode;
            this.isPaid = isPaid;
            this.subtotalTicket = subtotalTicket;
            this.subtotalFood = subtotalFood;
            this.discount = discount;
            this.total = total;
        }
    }

    // Sessions and Lists
    private User currentUser = null;
    private final List<User> mockUsers = new ArrayList<>();
    private final List<Ticket> bookedTickets = new ArrayList<>();
    private boolean isBookingPending = false;
    private ActivityMainBinding binding;

    // State parameters
    private View activeMainScreen;
    private View activeTab;
    private String bookingMovieTitle = "";
    private String bookingShowtime = "";
    private final double seatPrice = 80000.0; // 80k VND per seat
    private final double popcornPrice = 85000.0; // 85k VND per popcorn set

    // Layout references
    private View layoutLogin, layoutRegister, layoutChangePassword, layoutAppContent, layoutBooking;
    private View viewTabHome, viewTabCinemas, viewTabTickets, viewTabProfile;

    // Bottom Navigation views
    private LinearLayout navBtnHome, navBtnPlaces, navBtnTickets, navBtnProfile;
    private ImageView navIconHome, navIconPlaces, navIconTickets, navIconProfile;
    private TextView navTextHome, navTextPlaces, navTextTickets, navTextProfile;

    // User greeting fields
    private TextView tvTopUserGreet, tvProfileName, tvProfileMembership, tvProfileDetails;
    private MaterialCardView panelProfileAvatarContainer;
    private ImageView imgProfileAvatar;
    private Button btnProfileChangePass, btnProfileLogout;

    // Password credentials inputs
    private TextInputEditText etLoginEmail, etLoginPassword;
    private TextInputEditText etRegName, etRegPhone, etRegEmail, etRegPassword;
    private CheckBox cbRegTerms;

    // Change Password inputs
    private TextInputEditText etCpOld, etCpNew, etCpConfirm;

    // Interactive booking seats checkboxes
    private android.widget.TableLayout tableSeatGrid;
    private TextView tvBookingChosenSeatsLabel;
    private final List<String> selectedSeatsList = new ArrayList<>();
    private final java.util.Set<String> preBookedSeats = new java.util.HashSet<>(java.util.Arrays.asList("A5", "A6", "C3", "C4", "C5", "F6", "F7", "H2", "H3", "J10", "J11"));
    
    private CheckBox cbAddPopcorn;
    private EditText etBookingVoucher;

    // Interactive pricing labels
    private TextView tvBillSeatTotals, tvBillConcessionTotals, tvBillDiscount, tvBillGrandTotal;
    private TextView tvBookingMovieTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize user database with mock user references
        mockUsers.add(new User("Sơn Tùng M-TP", "mtp@gmail.com", "0901234567", "123456"));
        mockUsers.add(new User("CinePass Member", "user@cinepass.com", "0909998887", "password"));

        // Initialize UI Views
        initUI();

        // Register action listeners
        setupListeners();

        // Default screen state mapping
        currentUser = null;
        loadUserData();
        switchToScreen(layoutAppContent);
        switchToTab(viewTabHome);
    }

    private void initUI() {
        // App Main Screens
        layoutLogin = binding.layoutLogin;
        layoutRegister = binding.layoutRegister;
        layoutChangePassword = binding.layoutChangePassword;
        layoutAppContent = binding.layoutAppContent;
        layoutBooking = binding.layoutBooking;

        // Dashboard content tabs
        viewTabHome = binding.viewTabHome;
        viewTabCinemas = binding.viewTabCinemas;
        viewTabTickets = binding.viewTabTickets;
        viewTabProfile = binding.viewTabProfile;

        // Navigation bottom panel bindings
        navBtnHome = binding.navBtnHome;
        navBtnPlaces = binding.navBtnPlaces;
        navBtnTickets = binding.navBtnTickets;
        navBtnProfile = binding.navBtnProfile;

        navIconHome = binding.navIconHome;
        navIconPlaces = binding.navIconPlaces;
        navIconTickets = binding.navIconTickets;
        navIconProfile = binding.navIconProfile;

        navTextHome = binding.navTextHome;
        navTextPlaces = binding.navTextPlaces;
        navTextTickets = binding.navTextTickets;
        navTextProfile = binding.navTextProfile;

        // User profile and top label headers
        tvTopUserGreet = null;
        tvProfileName = binding.tvProfileName;
        tvProfileMembership = binding.tvProfileMembership;
        tvProfileDetails = binding.tvProfileDetails;
        panelProfileAvatarContainer = binding.panelProfileAvatarContainer;
        imgProfileAvatar = binding.imgProfileAvatar;
        btnProfileChangePass = binding.btnProfileChangePass;
        btnProfileLogout = binding.btnProfileLogout;

        // Inputs for login & registration
        etLoginEmail = binding.etLoginEmail;
        etLoginPassword = binding.etLoginPassword;
        etRegName = binding.etRegName;
        etRegPhone = binding.etRegPhone;
        etRegEmail = binding.etRegEmail;
        etRegPassword = binding.etRegPassword;
        cbRegTerms = binding.cbRegTerms;

        // Change password inputs
        etCpOld = binding.etCpOld;
        etCpNew = binding.etCpNew;
        etCpConfirm = binding.etCpConfirm;

        // Seating checkboxes
        tableSeatGrid = binding.tableSeatGrid;
        tvBookingChosenSeatsLabel = binding.tvBookingChosenSeatsLabel;

        // Popcorn snacks
        cbAddPopcorn = binding.cbAddPopcorn;
        etBookingVoucher = binding.etBookingVoucher;

        // Book details
        tvBillSeatTotals = binding.tvBillSeatTotals;
        tvBillConcessionTotals = binding.tvBillConcessionTotals;
        tvBillDiscount = binding.tvBillDiscount;
        tvBillGrandTotal = binding.tvBillGrandTotal;
        tvBookingMovieTitle = binding.tvBookingMovieTitle;
    }

    private void setupListeners() {
        // --- Navigation Routing Buttons ---
        binding.tvGoRegister.setOnClickListener(v -> switchToScreen(layoutRegister));
        binding.tvGoLogin.setOnClickListener(v -> switchToScreen(layoutLogin));

        // Submit action Login screen
        binding.btnLoginSubmit.setOnClickListener(v -> performLogin());

        // Anonymous guest access logic
        binding.btnLoginGuest.setOnClickListener(v -> performGuestAccess());

        // Submit registration
        binding.btnRegSubmit.setOnClickListener(v -> performRegistration());

        // Go profile tab change password button
        binding.btnProfileChangePass.setOnClickListener(v -> {
            switchToScreen(layoutChangePassword);
            etCpOld.setText("");
            etCpNew.setText("");
            etCpConfirm.setText("");
        });

        // Submit change password
        binding.btnCpSubmit.setOnClickListener(v -> performChangePassword());

        // Go back change password
        binding.btnCpBack.setOnClickListener(v -> switchToScreen(layoutAppContent));

        // Profile logout
        binding.btnProfileLogout.setOnClickListener(v -> performLogout());

        // --- Bottom Tab Bar bindings ---
        navBtnHome.setOnClickListener(v -> switchToTab(viewTabHome));
        navBtnPlaces.setOnClickListener(v -> switchToTab(viewTabCinemas));
        navBtnTickets.setOnClickListener(v -> switchToTab(viewTabTickets));
        navBtnProfile.setOnClickListener(v -> switchToTab(viewTabProfile));

        // --- Movie showtime trigger handles ---
        binding.btnBookM1.setOnClickListener(v -> initiateBooking("Đấu Trường Sinh Tử", "14:15"));
        binding.btnBookM2.setOnClickListener(v -> initiateBooking("Người Nhện: Di Sản", "19:00"));
        if (binding.btnBookM3 != null) {
            binding.btnBookM3.setOnClickListener(v -> initiateBooking("MA XÓ - T18", "21:30"));
        }

        // Hamburger menu drawer top button routing
        if (binding.btnOpenMenuDrawer != null) {
            binding.btnOpenMenuDrawer.setOnClickListener(v -> switchToTab(viewTabProfile));
        }

        // Go back booking layout screen triggers
        if (binding.btnBookingBack != null) {
            binding.btnBookingBack.setOnClickListener(v -> switchToScreen(layoutAppContent));
        }
        if (binding.btnBookingCustomBack != null) {
            binding.btnBookingCustomBack.setOnClickListener(v -> switchToScreen(layoutAppContent));
        }

        // --- Pricing listeners for responsive recalculations ---
        cbAddPopcorn.setOnCheckedChangeListener((buttonView, isChecked) -> recalculatePricing());

        etBookingVoucher.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                recalculatePricing();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Confirm ticket payout submission
        binding.btnBookingConfirmUnpaid.setOnClickListener(v -> submitTicketBooking());
    }

    // Login process
    private void performLogin() {
        String email = etLoginEmail.getText().toString().trim();
        String password = etLoginPassword.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ email và mật khẩu!", Toast.LENGTH_SHORT).show();
            return;
        }

        User found = null;
        for (User u : mockUsers) {
            if (u.email.equalsIgnoreCase(email) && u.password.equals(password)) {
                found = u;
                break;
            }
        }

        if (found != null) {
            currentUser = found;
            Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
            loadUserData();
            if (isBookingPending) {
                isBookingPending = false;
                switchToScreen(layoutBooking);
            } else {
                switchToScreen(layoutAppContent);
                switchToTab(viewTabHome);
            }
        } else {
            Toast.makeText(this, "Đăng nhập thất bại. Vui lòng kiểm tra lại tài khoản!", Toast.LENGTH_SHORT).show();
        }
    }

    // Guest entrance bypass authentication
    private void performGuestAccess() {
        currentUser = null;
        Toast.makeText(this, "Trải nghiệm rạp phim với tư cách Khách!", Toast.LENGTH_SHORT).show();
        loadUserData();
        if (isBookingPending) {
            isBookingPending = false;
            switchToScreen(layoutBooking);
        } else {
            switchToScreen(layoutAppContent);
            switchToTab(viewTabHome);
        }
    }

    // New profile registration flow
    private void performRegistration() {
        String name = etRegName.getText().toString().trim();
        String phone = etRegPhone.getText().toString().trim();
        String email = etRegEmail.getText().toString().trim();
        String password = etRegPassword.getText().toString();
        boolean termsChecked = cbRegTerms.isChecked();

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ các thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Mật khẩu tối thiểu có 6 ký tự!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!termsChecked) {
            Toast.makeText(this, "Vui lòng chấp nhận điều khoản để đăng ký!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Add new user model reference
        User newUser = new User(name, email, phone, password);
        mockUsers.add(newUser);

        Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
        switchToScreen(layoutLogin);
        etLoginEmail.setText(email);
        etLoginPassword.setText(password);
    }

    // Edit current profile credentials
    private void performChangePassword() {
        if (currentUser == null) {
            Toast.makeText(this, "Trạng thái người dùng không hợp lệ!", Toast.LENGTH_SHORT).show();
            return;
        }

        String oldPass = etCpOld.getText().toString();
        String newPass = etCpNew.getText().toString();
        String confirmPass = etCpConfirm.getText().toString();

        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ mật khẩu!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!oldPass.equals(currentUser.password)) {
            Toast.makeText(this, "Mật khẩu hiện tại không chính xác!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (newPass.length() < 6) {
            Toast.makeText(this, "Mật khẩu mới tối thiểu 6 ký tự!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPass.equals(confirmPass)) {
            Toast.makeText(this, "Mật khẩu xác nhận không khớp!", Toast.LENGTH_SHORT).show();
            return;
        }

        currentUser.password = newPass;
        Toast.makeText(this, "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show();
        switchToScreen(layoutAppContent);
        switchToTab(viewTabProfile);
    }

    // Remove authentication session
    private void performLogout() {
        currentUser = null;
        Toast.makeText(this, "Đã đăng xuất tài khoản!", Toast.LENGTH_SHORT).show();
        switchToScreen(layoutLogin);
        etLoginEmail.setText("");
        etLoginPassword.setText("");
        bookedTickets.clear();
    }

    // Initiate interactive movie booking configuration states
    private void initiateBooking(String movieTitle, String showtime) {
        bookingMovieTitle = movieTitle;
        bookingShowtime = showtime;

        tvBookingMovieTitle.setText("ĐẶT VÉ: " + movieTitle.toUpperCase());

        // Reset snacks & vouchers
        cbAddPopcorn.setChecked(false);
        etBookingVoucher.setText("");

        // Generate 132-seat grid dynamically
        generateSeatGrid();

        recalculatePricing();
        switchToScreen(layoutBooking);
    }

    private void generateSeatGrid() {
        tableSeatGrid.removeAllViews();
        selectedSeatsList.clear();
        updateChosenSeatsLabel();

        char[] rowLetters = {'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L'};
        int columns = 11;

        for (char rowLetter : rowLetters) {
            android.widget.TableRow row = new android.widget.TableRow(this);
            row.setLayoutParams(new TableLayout.LayoutParams(
                TableLayout.LayoutParams.WRAP_CONTENT,
                TableLayout.LayoutParams.WRAP_CONTENT
            ));

            // Left row label header
            TextView leftLabel = new TextView(this);
            leftLabel.setText(String.valueOf(rowLetter));
            leftLabel.setTextColor(Color.parseColor("#718096"));
            leftLabel.setTextSize(12);
            leftLabel.setGravity(android.view.Gravity.CENTER);
            leftLabel.setPadding(8, 8, 16, 8);
            row.addView(leftLabel);

            for (int col = 1; col <= columns; col++) {
                final String seatId = "" + rowLetter + col;

                // Path aisles (left and right walks)
                if (col == 3 || col == 10) {
                    View aisle = new View(this);
                    aisle.setLayoutParams(new android.widget.TableRow.LayoutParams(16, android.widget.TableRow.LayoutParams.MATCH_PARENT));
                    row.addView(aisle);
                }

                CheckBox cb = new CheckBox(this);
                // Convert 32dp to pixels for square layout
                float scale = getResources().getDisplayMetrics().density;
                int sizeInPx = (int) (32 * scale + 0.5f);
                android.widget.TableRow.LayoutParams lp = new android.widget.TableRow.LayoutParams(sizeInPx, sizeInPx);
                lp.setMargins(4, 4, 4, 4);
                cb.setLayoutParams(lp);
                cb.setText(String.valueOf(col));
                cb.setTextColor(Color.WHITE);
                cb.setTextSize(10);
                cb.setGravity(android.view.Gravity.CENTER);
                cb.setButtonDrawable(null); // remove circle icon to make it a customizable tile rectangle
                cb.setPadding(0, 0, 0, 0);

                // Check pre-booked status
                boolean isPreBooked = preBookedSeats.contains(seatId);
                if (isPreBooked) {
                    cb.setEnabled(false);
                    cb.setAlpha(0.6f);
                    cb.setBackgroundColor(Color.parseColor("#EF4444")); // Red suggesting taken
                    cb.setText("X"); // Mark with an X to suggest taken
                } else {
                    // Check seat type for background colors
                    if (rowLetter == 'A' || rowLetter == 'B' || rowLetter == 'C') {
                        // Normal seats - Grey (Color hex #374151)
                        cb.setBackgroundColor(Color.parseColor("#374151"));
                    } else if (rowLetter == 'J' || rowLetter == 'K' || rowLetter == 'L') {
                        // Double seats - Crimson Red (Color hex #991B1B)
                        cb.setBackgroundColor(Color.parseColor("#991B1B"));
                    } else {
                        // VIP seats - Orange (Color hex #D97706)
                        cb.setBackgroundColor(Color.parseColor("#D97706"));
                    }
                }

                cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (isChecked) {
                        selectedSeatsList.add(seatId);
                        cb.setBackgroundColor(Color.parseColor("#3B82F6")); // Blue select
                    } else {
                        selectedSeatsList.remove(seatId);
                        // Reset background
                        if (rowLetter == 'A' || rowLetter == 'B' || rowLetter == 'C') {
                            cb.setBackgroundColor(Color.parseColor("#374151"));
                        } else if (rowLetter == 'J' || rowLetter == 'K' || rowLetter == 'L') {
                            cb.setBackgroundColor(Color.parseColor("#991B1B"));
                        } else {
                            cb.setBackgroundColor(Color.parseColor("#D97706"));
                        }
                    }
                    updateChosenSeatsLabel();
                    recalculatePricing();
                });

                row.addView(cb);
            }

            // Right row label footer
            TextView rightLabel = new TextView(this);
            rightLabel.setText(String.valueOf(rowLetter));
            rightLabel.setTextColor(Color.parseColor("#718096"));
            rightLabel.setTextSize(12);
            rightLabel.setGravity(android.view.Gravity.CENTER);
            rightLabel.setPadding(16, 8, 8, 8);
            row.addView(rightLabel);

            tableSeatGrid.addView(row);
        }
    }

    private void updateChosenSeatsLabel() {
        if (selectedSeatsList.isEmpty()) {
            tvBookingChosenSeatsLabel.setText("Ghế đã chọn: Chưa chọn");
        } else {
            StringBuilder sb = new StringBuilder("Ghế đã chọn: ");
            for (int i = 0; i < selectedSeatsList.size(); i++) {
                sb.append(selectedSeatsList.get(i));
                if (i < selectedSeatsList.size() - 1) {
                    sb.append(", ");
                }
            }
            tvBookingChosenSeatsLabel.setText(sb.toString());
        }
    }

    // Dynamic price calculation
    private void recalculatePricing() {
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

        double concessionTotal = cbAddPopcorn.isChecked() ? popcornPrice : 0.0;

        String voucher = etBookingVoucher.getText().toString().trim();
        double discountAmount = 0.0;
        if (voucher.equalsIgnoreCase("CINEPASS10") && ticketTotal > 0) {
            discountAmount = ticketTotal * 0.10; // 10% discount on tickets
        }

        double grandTotal = ticketTotal + concessionTotal - discountAmount;
        if (grandTotal < 0) grandTotal = 0.0;

        DecimalFormat df = new DecimalFormat("#,###");
        tvBillSeatTotals.setText("Ghế và vé: " + (ticketTotal == 0 ? "0đ" : df.format(ticketTotal) + "đ (" + selectedSeatsList.size() + " ghế)"));
        tvBillConcessionTotals.setText("Đồ ăn uống: " + (concessionTotal == 0 ? "0đ" : df.format(concessionTotal) + "đ"));
        tvBillDiscount.setText("Giảm giá: " + (discountAmount == 0 ? "0đ" : "-" + df.format(discountAmount) + "đ"));
        tvBillGrandTotal.setText(df.format(grandTotal) + "đ");
    }

    // Final ticket payment execution
    private void submitTicketBooking() {
        if (currentUser == null) {
            isBookingPending = true;
            Toast.makeText(this, "Vui lòng đăng nhập để tiến hành đặt vé!", Toast.LENGTH_SHORT).show();
            switchToScreen(layoutLogin);
            return;
        }

        if (selectedSeatsList.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn ít nhất một ghế ngồi!", Toast.LENGTH_SHORT).show();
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

        double foodCost = cbAddPopcorn.isChecked() ? popcornPrice : 0.0;
        double promoDiscount = 0.0;
        if (etBookingVoucher.getText().toString().trim().equalsIgnoreCase("CINEPASS10")) {
            promoDiscount = ticketCost * 0.10;
        }

        double grandTotal = ticketCost + foodCost - promoDiscount;
        if (grandTotal < 0) grandTotal = 0.0;

        // Generate Order Code ID
        int randomId = new Random().nextInt(90000) + 10000;
        String finalOrderCode = "CP-" + randomId;

        // Save Ticket instance
        Ticket entry = new Ticket(bookingMovieTitle, bookingShowtime, seatsStr.toString(), finalOrderCode, true,
                ticketCost, foodCost, promoDiscount, grandTotal);
        bookedTickets.add(entry);

        // Add loyalty points
        currentUser.points += 120;
        loadUserData();

        Toast.makeText(this, "Đặt vé thành công! Bạn được cộng +120 điểm thưởng.", Toast.LENGTH_LONG).show();

        // Navigate dynamically to standard Tickets Tab view
        switchToScreen(layoutAppContent);
        switchToTab(viewTabTickets);
    }

    // Refresh UI display metrics matching logged-in account metadata
    private void loadUserData() {
        if (currentUser == null) {
            if (tvTopUserGreet != null) {
                tvTopUserGreet.setText("Chào, Khách!");
            }
            
            // Set name text to "Đăng nhập"
            tvProfileName.setText("Đăng nhập");
            tvProfileName.setOnClickListener(v -> {
                isBookingPending = false;
                switchToScreen(layoutLogin);
                // Also empty fields so it is clean for entry
                etLoginEmail.setText("");
                etLoginPassword.setText("");
            });
            
            // Set default facebook-like avatar color and redirect click listener
            if (panelProfileAvatarContainer != null) {
                panelProfileAvatarContainer.setCardBackgroundColor(Color.parseColor("#E4E6EB"));
                panelProfileAvatarContainer.setOnClickListener(v -> {
                    isBookingPending = false;
                    switchToScreen(layoutLogin);
                    etLoginEmail.setText("");
                    etLoginPassword.setText("");
                });
            }
            if (imgProfileAvatar != null) {
                imgProfileAvatar.setColorFilter(Color.parseColor("#8A8D91"));
            }
            
            // Hide details and action buttons
            tvProfileMembership.setVisibility(View.GONE);
            tvProfileDetails.setVisibility(View.GONE);
            
            if (btnProfileChangePass != null) {
                btnProfileChangePass.setVisibility(View.GONE);
            }
            if (btnProfileLogout != null) {
                btnProfileLogout.setVisibility(View.GONE);
            }
        } else {
            if (tvTopUserGreet != null) {
                tvTopUserGreet.setText("Chào, " + currentUser.name + "!");
            }
            
            tvProfileName.setText(currentUser.name);
            tvProfileName.setOnClickListener(null);
            tvProfileName.setClickable(false);
            
            // Set logged-in avatar style with CinePass brand red background and white icon tint
            if (panelProfileAvatarContainer != null) {
                panelProfileAvatarContainer.setCardBackgroundColor(Color.parseColor("#E11D48"));
                panelProfileAvatarContainer.setOnClickListener(null);
                panelProfileAvatarContainer.setClickable(false);
            }
            if (imgProfileAvatar != null) {
                imgProfileAvatar.setColorFilter(Color.parseColor("#FFFFFF"));
            }
            
            // Show details and action buttons
            tvProfileMembership.setVisibility(View.VISIBLE);
            tvProfileMembership.setText(currentUser.rank + " • " + currentUser.points + " CP");
            
            tvProfileDetails.setVisibility(View.VISIBLE);
            tvProfileDetails.setText("Email: " + currentUser.email + "\nSố điện thoại: " + currentUser.phone + "\nGiới tính: Nam");
            
            if (btnProfileChangePass != null) {
                btnProfileChangePass.setVisibility(View.VISIBLE);
            }
            if (btnProfileLogout != null) {
                btnProfileLogout.setVisibility(View.VISIBLE);
            }
        }
    }

    // Smooth UI viewport helper swaps
    private void switchToScreen(View target) {
        layoutLogin.setVisibility(View.GONE);
        layoutRegister.setVisibility(View.GONE);
        layoutChangePassword.setVisibility(View.GONE);
        layoutAppContent.setVisibility(View.GONE);
        layoutBooking.setVisibility(View.GONE);

        target.setVisibility(View.VISIBLE);
        activeMainScreen = target;
    }

    // Handle dashboard active sub-tab viewports
    private void switchToTab(View targetTab) {
        viewTabHome.setVisibility(View.GONE);
        viewTabCinemas.setVisibility(View.GONE);
        viewTabTickets.setVisibility(View.GONE);
        viewTabProfile.setVisibility(View.GONE);

        targetTab.setVisibility(View.VISIBLE);
        activeTab = targetTab;

        // Update indicators
        updateBottomNavigationFocus();

        // Core business logic dynamic checking
        if (targetTab == viewTabTickets) {
            refreshTicketsPresentation();
        }
    }

    // Dynamic bottom focus color tint swapping
    private void updateBottomNavigationFocus() {
        // Reset shades
        int dimTheme = Color.parseColor("#A0AEC0");
        int brandTheme = Color.parseColor("#E11D48");

        navIconHome.setColorFilter(dimTheme);
        navTextHome.setTextColor(dimTheme);

        navIconPlaces.setColorFilter(dimTheme);
        navTextPlaces.setTextColor(dimTheme);

        navIconTickets.setColorFilter(dimTheme);
        navTextTickets.setTextColor(dimTheme);

        navIconProfile.setColorFilter(dimTheme);
        navTextProfile.setTextColor(dimTheme);

        if (activeTab == viewTabHome) {
            navIconHome.setColorFilter(brandTheme);
            navTextHome.setTextColor(brandTheme);
        } else if (activeTab == viewTabCinemas) {
            navIconPlaces.setColorFilter(brandTheme);
            navTextPlaces.setTextColor(brandTheme);
        } else if (activeTab == viewTabTickets) {
            navIconTickets.setColorFilter(brandTheme);
            navTextTickets.setTextColor(brandTheme);
        } else if (activeTab == viewTabProfile) {
            navIconProfile.setColorFilter(brandTheme);
            navTextProfile.setTextColor(brandTheme);
        }
    }

    // Render Ticket states
    private void refreshTicketsPresentation() {
        View panelGuest = binding.panelTicketGuest;
        View panelEmpty = binding.panelTicketEmpty;
        View panelList = binding.panelTicketList;

        panelGuest.setVisibility(View.GONE);
        panelEmpty.setVisibility(View.GONE);
        panelList.setVisibility(View.GONE);

        if (currentUser == null) {
            // Case A: Not logged in - "khi chưa đăng nhập sẽ không hiện gì cả"
            panelGuest.setVisibility(View.VISIBLE);
        } else if (bookedTickets.isEmpty()) {
            // Case B: Logged in, empty history - "khi đăng nhập mà người dùng chưa đặt thì cũng sẽ không hiện gì cả mà chỉ hiện bạn chưa đặt vé nào"
            panelEmpty.setVisibility(View.VISIBLE);
        } else {
            // Case C: Logged in and tickets placed successfully
            panelList.setVisibility(View.VISIBLE);

            // Fetch the last booked ticket
            Ticket latest = bookedTickets.get(bookedTickets.size() - 1);

            TextView title = binding.ticketMovieTitle;
            TextView statusBadge = binding.ticketStatusBadge;
            TextView showtimeText = binding.ticketTime;
            TextView seatsText = binding.ticketSeats;
            TextView orderCode = binding.ticketOrderCode;
            TextView welcomeMsg = binding.ticketFooterMsg;

            title.setText(latest.movieTitle);
            statusBadge.setText(latest.isPaid ? "ĐÃ THANH TOÁN" : "CHỜ THANH TOÁN");
            showtimeText.setText("Lịch chiếu: " + latest.showtime + " • Hôm nay");
            seatsText.setText("Vị trí ghế: " + latest.seats);
            orderCode.setText("Mã đơn vé: " + latest.orderCode);
            welcomeMsg.setText("QUÉT MÃ TẠI CỬA VÀO PHÒNG CHIẾU");
        }
    }
}
