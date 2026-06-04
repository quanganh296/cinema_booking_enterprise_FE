package com.example;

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
import androidx.appcompat.app.AppCompatActivity;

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
    private CheckBox sA1, sA2, sA3, sG11, sG12, sG13;
    private CheckBox cbAddPopcorn;
    private EditText etBookingVoucher;

    // Interactive pricing labels
    private TextView tvBillSeatTotals, tvBillConcessionTotals, tvBillDiscount, tvBillGrandTotal;
    private TextView tvBookingMovieTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize user database with mock user references
        mockUsers.add(new User("Sơn Tùng M-TP", "mtp@gmail.com", "0901234567", "123456"));
        mockUsers.add(new User("CinePass Member", "user@cinepass.com", "0909998887", "password"));

        // Initialize UI Views
        initUI();

        // Register action listeners
        setupListeners();

        // Default screen state mapping
        switchToScreen(layoutLogin);
    }

    private void initUI() {
        // App Main Screens
        layoutLogin = findViewById(R.id.layout_login);
        layoutRegister = findViewById(R.id.layout_register);
        layoutChangePassword = findViewById(R.id.layout_change_password);
        layoutAppContent = findViewById(R.id.layout_app_content);
        layoutBooking = findViewById(R.id.layout_booking);

        // Dashboard content tabs
        viewTabHome = findViewById(R.id.view_tab_home);
        viewTabCinemas = findViewById(R.id.view_tab_cinemas);
        viewTabTickets = findViewById(R.id.view_tab_tickets);
        viewTabProfile = findViewById(R.id.view_tab_profile);

        // Navigation bottom panel bindings
        navBtnHome = findViewById(R.id.nav_btn_home);
        navBtnPlaces = findViewById(R.id.nav_btn_places);
        navBtnTickets = findViewById(R.id.nav_btn_tickets);
        navBtnProfile = findViewById(R.id.nav_btn_profile);

        navIconHome = findViewById(R.id.nav_icon_home);
        navIconPlaces = findViewById(R.id.nav_icon_places);
        navIconTickets = findViewById(R.id.nav_icon_tickets);
        navIconProfile = findViewById(R.id.nav_icon_profile);

        navTextHome = findViewById(R.id.nav_text_home);
        navTextPlaces = findViewById(R.id.nav_text_places);
        navTextTickets = findViewById(R.id.nav_text_tickets);
        navTextProfile = findViewById(R.id.nav_text_profile);

        // User profile and top label headers
        tvTopUserGreet = findViewById(R.id.tv_top_user_greet);
        tvProfileName = findViewById(R.id.tv_profile_name);
        tvProfileMembership = findViewById(R.id.tv_profile_membership);
        tvProfileDetails = findViewById(R.id.tv_profile_details);
        panelProfileAvatarContainer = findViewById(R.id.panel_profile_avatar_container);
        imgProfileAvatar = findViewById(R.id.img_profile_avatar);
        btnProfileChangePass = findViewById(R.id.btn_profile_change_pass);
        btnProfileLogout = findViewById(R.id.btn_profile_logout);

        // Inputs for login & registration
        etLoginEmail = findViewById(R.id.et_login_email);
        etLoginPassword = findViewById(R.id.et_login_password);
        etRegName = findViewById(R.id.et_reg_name);
        etRegPhone = findViewById(R.id.et_reg_phone);
        etRegEmail = findViewById(R.id.et_reg_email);
        etRegPassword = findViewById(R.id.et_reg_password);
        cbRegTerms = findViewById(R.id.cb_reg_terms);

        // Change password inputs
        etCpOld = findViewById(R.id.et_cp_old);
        etCpNew = findViewById(R.id.et_cp_new);
        etCpConfirm = findViewById(R.id.et_cp_confirm);

        // Seating checkboxes
        sA1 = findViewById(R.id.seat_A1);
        sA2 = findViewById(R.id.seat_A2);
        sA3 = findViewById(R.id.seat_A3);
        sG11 = findViewById(R.id.seat_G11);
        sG12 = findViewById(R.id.seat_G12);
        sG13 = findViewById(R.id.seat_G13);

        // Popcorn snacks
        cbAddPopcorn = findViewById(R.id.cb_add_popcorn);
        etBookingVoucher = findViewById(R.id.et_booking_voucher);

        // Book details
        tvBillSeatTotals = findViewById(R.id.tv_bill_seat_totals);
        tvBillConcessionTotals = findViewById(R.id.tv_bill_concession_totals);
        tvBillDiscount = findViewById(R.id.tv_bill_discount);
        tvBillGrandTotal = findViewById(R.id.tv_bill_grand_total);
        tvBookingMovieTitle = findViewById(R.id.tv_booking_movie_title);
    }

    private void setupListeners() {
        // --- Navigation Routing Buttons ---
        findViewById(R.id.tv_go_register).setOnClickListener(v -> switchToScreen(layoutRegister));
        findViewById(R.id.tv_go_login).setOnClickListener(v -> switchToScreen(layoutLogin));

        // Submit action Login screen
        findViewById(R.id.btn_login_submit).setOnClickListener(v -> performLogin());

        // Anonymous guest access logic
        findViewById(R.id.btn_login_guest).setOnClickListener(v -> performGuestAccess());

        // Submit registration
        findViewById(R.id.btn_reg_submit).setOnClickListener(v -> performRegistration());

        // Go profile tab change password button
        findViewById(R.id.btn_profile_change_pass).setOnClickListener(v -> {
            switchToScreen(layoutChangePassword);
            etCpOld.setText("");
            etCpNew.setText("");
            etCpConfirm.setText("");
        });

        // Submit change password
        findViewById(R.id.btn_cp_submit).setOnClickListener(v -> performChangePassword());

        // Go back change password
        findViewById(R.id.btn_cp_back).setOnClickListener(v -> switchToScreen(layoutAppContent));

        // Profile logout
        findViewById(R.id.btn_profile_logout).setOnClickListener(v -> performLogout());

        // --- Bottom Tab Bar bindings ---
        navBtnHome.setOnClickListener(v -> switchToTab(viewTabHome));
        navBtnPlaces.setOnClickListener(v -> switchToTab(viewTabCinemas));
        navBtnTickets.setOnClickListener(v -> switchToTab(viewTabTickets));
        navBtnProfile.setOnClickListener(v -> switchToTab(viewTabProfile));

        // --- Movie showtime trigger handles ---
        findViewById(R.id.btn_book_m1).setOnClickListener(v -> initiateBooking("Đấu Trường Sinh Tử: Sự Nổi Dậy", "14:15"));
        findViewById(R.id.btn_book_m2).setOnClickListener(v -> initiateBooking("Người Nhện: Di Sản", "19:00"));

        // Go back booking layout screen trigger
        findViewById(R.id.btn_booking_back).setOnClickListener(v -> switchToScreen(layoutAppContent));

        // --- Pricing listeners for responsive recalculations ---
        CompoundButton.OnCheckedChangeListener priceListener = (buttonView, isChecked) -> recalculatePricing();
        sA1.setOnCheckedChangeListener(priceListener);
        sA2.setOnCheckedChangeListener(priceListener);
        sA3.setOnCheckedChangeListener(priceListener);
        sG11.setOnCheckedChangeListener(priceListener);
        sG12.setOnCheckedChangeListener(priceListener);
        sG13.setOnCheckedChangeListener(priceListener);
        cbAddPopcorn.setOnCheckedChangeListener(priceListener);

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
        findViewById(R.id.btn_booking_confirm_unpaid).setOnClickListener(v -> submitTicketBooking());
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
            switchToScreen(layoutAppContent);
            switchToTab(viewTabHome);
        } else {
            Toast.makeText(this, "Đăng nhập thất bại. Vui lòng kiểm tra lại tài khoản!", Toast.LENGTH_SHORT).show();
        }
    }

    // Guest entrance bypass authentication
    private void performGuestAccess() {
        currentUser = null;
        Toast.makeText(this, "Trải nghiệm rạp phim với tư cách Khách!", Toast.LENGTH_SHORT).show();
        loadUserData();
        switchToScreen(layoutAppContent);
        switchToTab(viewTabHome);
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

        // Reset inputs
        sA1.setChecked(false);
        sA2.setChecked(false);
        sA3.setChecked(false);
        sG11.setChecked(false);
        sG12.setChecked(false);
        sG13.setChecked(false);
        cbAddPopcorn.setChecked(false);
        etBookingVoucher.setText("");

        recalculatePricing();
        switchToScreen(layoutBooking);
    }

    // Dynamic price calculation
    private void recalculatePricing() {
        int seatsCount = 0;
        if (sA1.isChecked()) seatsCount++;
        if (sA2.isChecked()) seatsCount++;
        if (sA3.isChecked()) seatsCount++;
        if (sG11.isChecked()) seatsCount++;
        if (sG12.isChecked()) seatsCount++;
        if (sG13.isChecked()) seatsCount++;

        double ticketTotal = seatsCount * seatPrice;
        double concessionTotal = cbAddPopcorn.isChecked() ? popcornPrice : 0.0;

        String voucher = etBookingVoucher.getText().toString().trim();
        double discountAmount = 0.0;
        if (voucher.equalsIgnoreCase("CINEPASS10") && ticketTotal > 0) {
            discountAmount = ticketTotal * 0.10; // 10% discount on tickets
        }

        double grandTotal = ticketTotal + concessionTotal - discountAmount;
        if (grandTotal < 0) grandTotal = 0.0;

        DecimalFormat df = new DecimalFormat("#,###");
        tvBillSeatTotals.setText("Ghế và vé: " + (ticketTotal == 0 ? "0đ" : df.format(ticketTotal) + "đ (" + seatsCount + " ghế)"));
        tvBillConcessionTotals.setText("Đồ ăn uống: " + (concessionTotal == 0 ? "0đ" : df.format(concessionTotal) + "đ"));
        tvBillDiscount.setText("Giảm giá: " + (discountAmount == 0 ? "0đ" : "-" + df.format(discountAmount) + "đ"));
        tvBillGrandTotal.setText(df.format(grandTotal) + "đ");
    }

    // Final ticket payment execution
    private void submitTicketBooking() {
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để tiến hành đặt vé!", Toast.LENGTH_SHORT).show();
            // Redirect to registration screen or login screen optionally
            switchToScreen(layoutLogin);
            return;
        }

        List<String> chosenSeats = new ArrayList<>();
        if (sA1.isChecked()) chosenSeats.add("A1");
        if (sA2.isChecked()) chosenSeats.add("A2");
        if (sA3.isChecked()) chosenSeats.add("A3");
        if (sG11.isChecked()) chosenSeats.add("G11");
        if (sG12.isChecked()) chosenSeats.add("G12");
        if (sG13.isChecked()) chosenSeats.add("G13");

        if (chosenSeats.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn ít nhất một ghế ngồi!", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder seatsStr = new StringBuilder();
        for (int i = 0; i < chosenSeats.size(); i++) {
            seatsStr.append(chosenSeats.get(i));
            if (i < chosenSeats.size() - 1) seatsStr.append(", ");
        }

        double ticketCost = chosenSeats.size() * seatPrice;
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
            tvTopUserGreet.setText("Chào, Khách!");
            
            // Set name text to "Đăng nhập"
            tvProfileName.setText("Đăng nhập");
            tvProfileName.setOnClickListener(v -> {
                switchToScreen(layoutLogin);
                // Also empty fields so it is clean for entry
                etLoginEmail.setText("");
                etLoginPassword.setText("");
            });
            
            // Set default facebook-like avatar color and redirect click listener
            if (panelProfileAvatarContainer != null) {
                panelProfileAvatarContainer.setCardBackgroundColor(Color.parseColor("#E4E6EB"));
                panelProfileAvatarContainer.setOnClickListener(v -> {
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
            tvTopUserGreet.setText("Chào, " + currentUser.name + "!");
            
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
        View panelGuest = findViewById(R.id.panel_ticket_guest);
        View panelEmpty = findViewById(R.id.panel_ticket_empty);
        View panelList = findViewById(R.id.panel_ticket_list);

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

            TextView title = findViewById(R.id.ticket_movie_title);
            TextView statusBadge = findViewById(R.id.ticket_status_badge);
            TextView showtimeText = findViewById(R.id.ticket_time);
            TextView seatsText = findViewById(R.id.ticket_seats);
            TextView orderCode = findViewById(R.id.ticket_order_code);
            TextView welcomeMsg = findViewById(R.id.ticket_footer_msg);

            title.setText(latest.movieTitle);
            statusBadge.setText(latest.isPaid ? "ĐÃ THANH TOÁN" : "CHỜ THANH TOÁN");
            showtimeText.setText("Lịch chiếu: " + latest.showtime + " • Hôm nay");
            seatsText.setText("Vị trí ghế: " + latest.seats);
            orderCode.setText("Mã đơn vé: " + latest.orderCode);
            welcomeMsg.setText("QUÉT MÃ TẠI CỬA VÀO PHÒNG CHIẾU");
        }
    }
}
