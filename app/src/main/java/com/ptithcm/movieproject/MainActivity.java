package com.ptithcm.movieproject;

import android.graphics.Color;
import android.os.Bundle;
import android.content.Intent;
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
import android.widget.FrameLayout;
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
        public String avatarUriString;

        public User(String name, String email, String phone, String password) {
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.password = password;
            this.points = 0; // Default loyalty points
            this.rank = "Thành viên thường";
            this.avatarUriString = null;
        }
    }

    public static class Ticket {
        public String userEmail;
        public String movieTitle;
        public String showtime;
        public String seats;
        public String orderCode;
        public boolean isPaid;
        public double subtotalTicket;
        public double subtotalFood;
        public double discount;
        public double total;
        public String bookingDate;
        public long bookingTimestamp = System.currentTimeMillis();

        public Ticket(String userEmail, String movieTitle, String showtime, String seats, String orderCode, boolean isPaid,
                      double subtotalTicket, double subtotalFood, double discount, double total, String bookingDate) {
            this.userEmail = userEmail;
            this.movieTitle = movieTitle;
            this.showtime = showtime;
            this.seats = seats;
            this.orderCode = orderCode;
            this.isPaid = isPaid;
            this.subtotalTicket = subtotalTicket;
            this.subtotalFood = subtotalFood;
            this.discount = discount;
            this.total = total;
            this.bookingDate = bookingDate;
            this.bookingTimestamp = System.currentTimeMillis();
        }

        public Ticket(String userEmail, String movieTitle, String showtime, String seats, String orderCode, boolean isPaid,
                      double subtotalTicket, double subtotalFood, double discount, double total, String bookingDate, long bookingTimestamp) {
            this(userEmail, movieTitle, showtime, seats, orderCode, isPaid, subtotalTicket, subtotalFood, discount, total, bookingDate);
            this.bookingTimestamp = bookingTimestamp;
        }
    }

    public static class NowShowingMovie {
        public String title;
        public String genre;
        public String imageHint;
        public NowShowingMovie(String title, String genre, String imageHint) {
            this.title = title;
            this.genre = genre;
            this.imageHint = imageHint;
        }
    }

    public static class ComingSoonMovie {
        public String title;
        public String releaseDate;
        public String genre;
        public String synopsis;
        public ComingSoonMovie(String title, String releaseDate, String genre, String synopsis) {
            this.title = title;
            this.releaseDate = releaseDate;
            this.genre = genre;
            this.synopsis = synopsis;
        }
    }

    public static class Promotion {
        public String title;
        public String summary;
        public String details;

        public String imageResName;
        public Promotion(String title, String summary, String details, String imageResName) {
            this.title = title;
            this.summary = summary;
            this.details = details;
            this.imageResName = imageResName;
        }
    }

    public static class Cinema {
        public String name;
        public String address;
        public String hours;
        public String phone;
        public String accentColor;
        
        public Cinema(String name, String address, String hours, String phone, String accentColor) {
            this.name = name;
            this.address = address;
            this.hours = hours;
            this.phone = phone;
            this.accentColor = accentColor;
        }
    }

    public static class BannerSlide {
        public String subTitle;
        public String title;
        public String dateInfo;
        public int colorBg;
        public String movieTitleToBook;

        public BannerSlide(String subTitle, String title, String dateInfo, int colorBg, String movieTitleToBook) {
            this.subTitle = subTitle;
            this.title = title;
            this.dateInfo = dateInfo;
            this.colorBg = colorBg;
            this.movieTitleToBook = movieTitleToBook;
        }
    }

    // Sessions and Lists
    private final List<BannerSlide> bannerSlides = new ArrayList<>();
    private int currentBannerIndex = 0;
    private User currentUser = null;
    private final List<User> mockUsers = new ArrayList<>();
    private final List<Ticket> bookedTickets = new ArrayList<>();
    private final List<NowShowingMovie> nowShowingMoviesList = new ArrayList<>();
    private final List<ComingSoonMovie> comingSoonMoviesList = new ArrayList<>();
    private final List<Promotion> promotionsList = new ArrayList<>();
    private final List<String> selectedHotMovieTitles = new ArrayList<>();
    private final List<Cinema> cinemasList = new ArrayList<>();
    private com.ptithcm.movieproject.storage.MovieDatabaseHelper movieDbHelper;
    private boolean isBookingPending = false;
    private ActivityMainBinding binding;
    private boolean isEnglishActive = false;

    // State parameters
    private View activeMainScreen;
    private View activeTab;
    private String bookingMovieTitle = "";
    private String bookingShowtime = "";
    private final double seatPrice = 80000.0; // 80k VND per seat
    private final double popcornPrice = 85000.0; // 85k VND per popcorn set
    
    // Avatar upload and countdown payment variables
    private static final int REQUEST_CODE_PICK_AVATAR = 1001;
    private android.net.Uri selectedAvatarUri = null;
    private android.os.CountDownTimer paymentCountDownTimer = null;
    private int ticketCurrentPage = 0;

    // Layout references
    private View layoutLogin, layoutRegister, layoutChangePassword, layoutAppContent, layoutBooking, layoutItemDetail, layoutShowtimeSelection, layoutCinemaDetail, layoutPaymentScreen;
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
    private TextInputEditText etRegName, etRegPhone, etRegEmail, etRegPassword, etRegConfirmPassword;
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

    // Search Bar elements
    private EditText etHomeSearch;
    private View layoutSearchResults;
    private LinearLayout layoutSearchResultsList;

    // Custom Drawer elements
    private View layoutCustomDrawer;
    private View menuProfile, menuBookingHistory, menuVouchers, menuSettings, menuSupport;
    private Button btnCloseCustomDrawer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize user database with mock or saved user references
        loadMockUsersFromPrefs();

        // Initialize lists & metadata
        initDataLists();
        chooseRandomHotMovies();
        loadBookedTicketsFromPrefs();

        // Initialize UI Views
        initUI();
        loadStaticMoviePosters();

        // Register action listeners
        setupListeners();

        // Default screen state mapping
        currentUser = null;
        loadUserData();
        switchToScreen(layoutAppContent);
        switchToTab(viewTabHome);
        applyLanguage();
        startTicketsPruning();
    }

    @Override
    protected void onDestroy() {
        stopTicketsPruning();
        if (paymentCountDownTimer != null) {
            paymentCountDownTimer.cancel();
        }
        super.onDestroy();
    }

    private void initUI() {
        // App Main Screens
        layoutLogin = binding.layoutLogin;
        layoutRegister = binding.layoutRegister;
        layoutChangePassword = binding.layoutChangePassword;
        layoutAppContent = binding.layoutAppContent;
        layoutBooking = binding.layoutBooking;
        layoutItemDetail = binding.layoutItemDetail;
        layoutShowtimeSelection = binding.layoutShowtimeSelection;
        layoutCinemaDetail = binding.layoutCinemaDetail;
        layoutPaymentScreen = binding.layoutPaymentScreen;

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
        etRegConfirmPassword = binding.etRegConfirmPassword;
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

        // Initialize Search & Custom Drawer Views
        etHomeSearch = binding.etHomeSearch;
        layoutSearchResults = binding.layoutSearchResults;
        layoutSearchResultsList = binding.layoutSearchResultsList;

        layoutCustomDrawer = binding.layoutCustomDrawer;
        menuProfile = binding.menuProfile;
        menuBookingHistory = binding.menuBookingHistory;
        menuVouchers = binding.menuVouchers;
        menuSettings = binding.menuSettings;
        menuSupport = binding.menuSupport;
        btnCloseCustomDrawer = binding.btnCloseCustomDrawer;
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

        // Go back from item detail full screen page
        if (binding.btnDetailBack != null) {
            binding.btnDetailBack.setOnClickListener(v -> switchToScreen(layoutAppContent));
        }

        // Go back from showtime selection full screen page
        if (binding.btnShowtimeBack != null) {
            binding.btnShowtimeBack.setOnClickListener(v -> switchToScreen(layoutAppContent));
        }

        // Go back from cinema detail full screen page
        if (binding.btnCinemaDetailBack != null) {
            binding.btnCinemaDetailBack.setOnClickListener(v -> {
                switchToScreen(layoutAppContent);
                switchToTab(viewTabCinemas);
            });
        }

        // Ensure btnCinemaDetailAction is completely set to GONE to show only info/image and no other action buttons
        if (binding.btnCinemaDetailAction != null) {
            binding.btnCinemaDetailAction.setVisibility(View.GONE);
        }

        // Profile logout
        binding.btnProfileLogout.setOnClickListener(v -> performLogout());

        // --- Bottom Tab Bar bindings ---
        navBtnHome.setOnClickListener(v -> switchToTab(viewTabHome));
        navBtnPlaces.setOnClickListener(v -> switchToTab(viewTabCinemas));
        navBtnTickets.setOnClickListener(v -> switchToTab(viewTabTickets));
        navBtnProfile.setOnClickListener(v -> switchToTab(viewTabProfile));

        // --- Movie showtime trigger handles ---
        binding.btnBookM1.setOnClickListener(v -> showShowtimeSelectionDialog("Phí Phông: Quỷ Mẫu Rừng Thiêng"));
        if (binding.btnBookM3 != null) {
            binding.btnBookM3.setOnClickListener(v -> showShowtimeSelectionDialog("Ma Xó"));
        }
        if (binding.btnBookM4 != null) {
            binding.btnBookM4.setOnClickListener(v -> showShowtimeSelectionDialog("Your Name"));
        }
        if (binding.btnBookM5 != null) {
            binding.btnBookM5.setOnClickListener(v -> showShowtimeSelectionDialog("Phim Điện Ảnh Doraemon: Nobita và Lâu Đài Dưới Đáy Biển"));
        }

        // Coming soon card clicks
        if (binding.btnBookSc1 != null) {
            binding.btnBookSc1.setOnClickListener(v -> {
                if (comingSoonMoviesList.isEmpty()) initDataLists();
                ComingSoonMovie item = comingSoonMoviesList.get(0);
                showComingSoonDialog(item.title, item.releaseDate, item.synopsis);
            });
        }
        if (binding.btnBookSc2 != null) {
            binding.btnBookSc2.setOnClickListener(v -> {
                if (comingSoonMoviesList.isEmpty()) initDataLists();
                ComingSoonMovie item = comingSoonMoviesList.get(1);
                showComingSoonDialog(item.title, item.releaseDate, item.synopsis);
            });
        }
        if (binding.btnBookSc3 != null) {
            binding.btnBookSc3.setOnClickListener(v -> {
                if (comingSoonMoviesList.isEmpty()) initDataLists();
                ComingSoonMovie item = comingSoonMoviesList.size() > 2 ? comingSoonMoviesList.get(2) : null;
                if (item != null) {
                    showComingSoonDialog(item.title, item.releaseDate, item.synopsis);
                } else {
                    showComingSoonDialog("Chàng Mèo Mang Mũ", "15/07/2026", "Tác phẩm 3D sống động về chú mèo mang nón sọc đỏ trắng kỳ diệu.");
                }
            });
        }
        if (binding.btnBookSc4 != null) {
            binding.btnBookSc4.setOnClickListener(v -> {
                if (comingSoonMoviesList.isEmpty()) initDataLists();
                ComingSoonMovie item = comingSoonMoviesList.size() > 3 ? comingSoonMoviesList.get(3) : null;
                if (item != null) {
                    showComingSoonDialog(item.title, item.releaseDate, item.synopsis);
                } else {
                    showComingSoonDialog("Cô Bé Ponyo dòng 4K", "15/12/2026", "Bản rực rỡ nâng cấp chất lượng cao 4K của kiệt tác hoạt hình Ghibli Ponyo.");
                }
            });
        }

        // Promo card clicks (Coupon 30k & Snacks Price)
        if (binding.btnPromo1 != null) {
            binding.btnPromo1.setOnClickListener(v -> {
                if (promotionsList.isEmpty()) initDataLists();
                showPromoDialog(promotionsList.get(0));
            });
        }
        if (binding.btnPromo2 != null) {
            binding.btnPromo2.setOnClickListener(v -> {
                if (promotionsList.isEmpty()) initDataLists();
                showPromoDialog(promotionsList.get(1));
            });
        }
        if (binding.btnPromo3 != null) {
            binding.btnPromo3.setOnClickListener(v -> {
                if (promotionsList.isEmpty()) initDataLists();
                Promotion item = promotionsList.size() > 2 ? promotionsList.get(2) : null;
                showPromoDialog(item != null ? item : new Promotion("Thứ Hai Vui Vẻ - Đồng giá 50k", "Suất Chiếu 2D đồng giá 50k ngày thứ 2 hàng tuần.", "Suất Chiếu 2D đồng giá 50k ngày thứ 2 hàng tuần.", "screen2"));
            });
        }
        if (binding.btnPromo4 != null) {
            binding.btnPromo4.setOnClickListener(v -> {
                if (promotionsList.isEmpty()) initDataLists();
                Promotion item = promotionsList.size() > 3 ? promotionsList.get(3) : null;
                showPromoDialog(item != null ? item : new Promotion("HSSV Đồng Giá 45k", "Ưu đãi tuyệt vời đồng giá vé 2D Standard 45k cho Học sinh - Sinh viên.", "Ưu đãi tuyệt vời đồng giá vé 2D Standard 45k cho Học sinh - Sinh viên.", "screen3"));
            });
        }

        // View All click triggers
        if (binding.btnViewAllNowShowing != null) {
            binding.btnViewAllNowShowing.setOnClickListener(v -> showViewAllDialog("Phim đang chiếu", "NOW_SHOWING"));
        }
        if (binding.btnViewAllComingSoon != null) {
            binding.btnViewAllComingSoon.setOnClickListener(v -> showViewAllDialog("Phim sắp chiếu", "COMING_SOON"));
        }
        if (binding.btnViewAllPromotions != null) {
            binding.btnViewAllPromotions.setOnClickListener(v -> showViewAllDialog("Ưu đãi/ Khuyến mãi", "PROMOTIONS"));
        }

        // Initialize and bind slider banner views
        setupBannerSlider();

        // Live search bar filter text watcher
        if (etHomeSearch != null) {
            etHomeSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    performLiveSearch(s.toString().trim());
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        // Drawers open/close
        if (binding.btnOpenMenuDrawer != null) {
            binding.btnOpenMenuDrawer.setOnClickListener(v -> {
                if (layoutCustomDrawer != null) {
                    layoutCustomDrawer.setVisibility(View.VISIBLE);
                }
            });
        }
        if (btnCloseCustomDrawer != null) {
            btnCloseCustomDrawer.setOnClickListener(v -> {
                layoutCustomDrawer.setVisibility(View.GONE);
            });
        }
        if (layoutCustomDrawer != null) {
            layoutCustomDrawer.setOnClickListener(v -> {
                layoutCustomDrawer.setVisibility(View.GONE);
            });
        }

        // Custom Drawer Menus Routing
        if (menuProfile != null) {
            menuProfile.setOnClickListener(v -> {
                layoutCustomDrawer.setVisibility(View.GONE);
                switchToTab(viewTabProfile);
            });
        }
        if (menuBookingHistory != null) {
            menuBookingHistory.setOnClickListener(v -> {
                layoutCustomDrawer.setVisibility(View.GONE);
                switchToTab(viewTabTickets);
            });
        }
        if (menuVouchers != null) {
            menuVouchers.setOnClickListener(v -> {
                layoutCustomDrawer.setVisibility(View.GONE);
                showSavedPromotionsPage();
            });
        }
        if (menuSettings != null) {
            menuSettings.setOnClickListener(v -> {
                layoutCustomDrawer.setVisibility(View.GONE);
                showSettingsDialog();
            });
        }
        if (menuSupport != null) {
            menuSupport.setOnClickListener(v -> {
                layoutCustomDrawer.setVisibility(View.GONE);
                showSupportDialog();
            });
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
            Toast.makeText(this, isEnglishActive ? "Please enter complete email and password!" : "Vui lòng nhập đầy đủ email và mật khẩu!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate format: gmail ending with @gmail.com and no other special/accented/strange characters
        String emailLower = email.toLowerCase();
        boolean isValidGmail = emailLower.matches("^[a-z0-9.]+@gmail\\.com$");
        if (!isValidGmail) {
            Toast.makeText(this, isEnglishActive ? "Email is not correct format (@gmail.com) or contains special characters!" : "Email không đúng định dạng (@gmail.com) hoặc chứa ký tự đặc biệt!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate password length
        if (password.length() < 8) {
            Toast.makeText(this, isEnglishActive ? "Password must contain at least 8 characters!" : "Mật khẩu phải chứa ít nhất 8 ký tự!", Toast.LENGTH_SHORT).show();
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
            Toast.makeText(this, isEnglishActive ? "Login successful!" : "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
            loadUserData();
            if (isBookingPending) {
                isBookingPending = false;
                switchToScreen(layoutBooking);
            } else {
                switchToScreen(layoutAppContent);
                switchToTab(viewTabHome);
            }
        } else {
            Toast.makeText(this, isEnglishActive ? "Login failed. Incorrect email or password!" : "Đăng nhập thất bại. Tài khoản hoặc mật khẩu không chính xác!", Toast.LENGTH_SHORT).show();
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
        String confirmPassword = etRegConfirmPassword != null ? etRegConfirmPassword.getText().toString() : "";
        boolean termsChecked = cbRegTerms.isChecked();

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, isEnglishActive ? "Please fill in all information fields!" : "Vui lòng điền đầy đủ các thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1. Gmail validation: must end with @gmail.com and contain no special/strange characters other than standard alphanumeric or dots in username.
        String emailLower = email.toLowerCase();
        boolean isValidGmail = emailLower.matches("^[a-z0-9.]+@gmail\\.com$");
        if (!isValidGmail) {
            Toast.makeText(this, isEnglishActive ? "Invalid email! Gmail must end with @gmail.com and contain no special characters." : "Email không hợp lệ! Gmail phải đúng định dạng (có đuôi @gmail.com ở sau và không chứa ký tự lạ/đặc biệt).", Toast.LENGTH_LONG).show();
            return;
        }

        // 2. Password validation: must be at least 8 characters
        if (password.length() < 8) {
            Toast.makeText(this, isEnglishActive ? "Password must contain at least 8 characters!" : "Mật khẩu phải từ 8 ký tự trở lên!", Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. Confirm password validation: password and confirmPassword must match
        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, isEnglishActive ? "Passwords do not match!" : "Mật khẩu và ô xác nhận mật khẩu không trùng khớp!", Toast.LENGTH_SHORT).show();
            return;
        }

        // 4. Phone validation: phone must be at least 10 digits and only containing numbers
        boolean isValidPhone = phone.length() >= 10 && phone.matches("^[0-9]+$");
        if (!isValidPhone) {
            Toast.makeText(this, isEnglishActive ? "Phone number must be at least 10 digits and contain numbers only!" : "Số điện thoại phải bao gồm từ 10 chữ số trở lên và không chứa ký tự khác!", Toast.LENGTH_LONG).show();
            return;
        }

        // 5. Terms agreement checkbox
        if (!termsChecked) {
            Toast.makeText(this, isEnglishActive ? "You must agree to the CinePass terms and conditions!" : "Bạn phải tích vào ô đồng ý với các điều khoản để đăng ký thành công!", Toast.LENGTH_LONG).show();
            return;
        }

        // Add new user model reference
        User newUser = new User(name, email, phone, password);
        mockUsers.add(newUser);
        saveMockUsersToPrefs();

        Toast.makeText(this, isEnglishActive ? "Registration successful!" : "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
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
        for (User u : mockUsers) {
            if (u.email.equalsIgnoreCase(currentUser.email)) {
                u.password = newPass;
                break;
            }
        }
        saveMockUsersToPrefs();
        Toast.makeText(this, "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show();
        switchToScreen(layoutAppContent);
        switchToTab(viewTabProfile);
    }

    // Remove authentication session
    private void performLogout() {
        currentUser = null;
        selectedAvatarUri = null;
        Toast.makeText(this, "Đã đăng xuất tài khoản!", Toast.LENGTH_SHORT).show();
        switchToScreen(layoutLogin);
        etLoginEmail.setText("");
        etLoginPassword.setText("");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_PICK_AVATAR && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedAvatarUri = data.getData();
            if (currentUser != null) {
                currentUser.avatarUriString = selectedAvatarUri.toString();
            }
            if (imgProfileAvatar != null) {
                // Clear white tint filter so that custom color photos render properly
                imgProfileAvatar.clearColorFilter();
                imgProfileAvatar.setPadding(0, 0, 0, 0); // Clear decorative margins to fit profile image perfectly inside circles
                imgProfileAvatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
                imgProfileAvatar.setImageURI(selectedAvatarUri);
                Toast.makeText(this, "Cập nhật ảnh đại diện thành công!", Toast.LENGTH_SHORT).show();
            }
        }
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
        boolean hasSeats = !selectedSeatsList.isEmpty();
        if (binding.btnBookingConfirmUnpaid != null) {
            binding.btnBookingConfirmUnpaid.setEnabled(hasSeats);
            binding.btnBookingConfirmUnpaid.setAlpha(hasSeats ? 1.0f : 0.5f);
        }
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

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", new java.util.Locale("vi"));
        String bookingDateStr = sdf.format(new java.util.Date());

        // Save Ticket instance (Starts as unpaid: false)
        Ticket entry = new Ticket(currentUser != null ? currentUser.email : "guest@cinepass.com", bookingMovieTitle, bookingShowtime, seatsStr.toString(), finalOrderCode, false,
                ticketCost, foodCost, promoDiscount, grandTotal, bookingDateStr);
        bookedTickets.add(entry);
        saveBookedTicketsToPrefs();

        loadUserData();

        Toast.makeText(this, "Đơn đặt vé thành công! Vui lòng hoàn tất thanh toán trong phần vé của tôi.", Toast.LENGTH_LONG).show();

        // Navigate dynamically to standard Tickets Tab view
        switchToScreen(layoutAppContent);
        switchToTab(viewTabTickets);
    }

    // Refresh UI display metrics matching logged-in account metadata
    private void loadUserData() {
        if (currentUser != null) {
            updateUserMembershipRank(currentUser);
            if (currentUser.avatarUriString != null) {
                selectedAvatarUri = android.net.Uri.parse(currentUser.avatarUriString);
            } else {
                selectedAvatarUri = null;
            }
        } else {
            selectedAvatarUri = null;
        }

        if (currentUser == null) {
            if (tvTopUserGreet != null) {
                tvTopUserGreet.setText("Chào, Khách!");
            }
            
            // Set name text to "Đăng nhập"
            tvProfileName.setText("Đăng nhập");
            View.OnClickListener loginRedirectListener = v -> {
                isBookingPending = false;
                switchToScreen(layoutLogin);
                // Also empty fields so it is clean for entry
                etLoginEmail.setText("");
                etLoginPassword.setText("");
            };
            tvProfileName.setOnClickListener(loginRedirectListener);
            
            // Set default facebook-like avatar color and redirect click listener
            if (panelProfileAvatarContainer != null) {
                panelProfileAvatarContainer.setCardBackgroundColor(Color.parseColor("#E4E6EB"));
                panelProfileAvatarContainer.setOnClickListener(loginRedirectListener);
                panelProfileAvatarContainer.setClickable(true);
            }
            if (imgProfileAvatar != null) {
                imgProfileAvatar.setOnClickListener(loginRedirectListener);
                imgProfileAvatar.setClickable(true);
                imgProfileAvatar.setColorFilter(Color.parseColor("#8A8D91"));
                imgProfileAvatar.setImageResource(R.drawable.ic_profile);
                int paddingDp = (int)(12 * getResources().getDisplayMetrics().density);
                imgProfileAvatar.setPadding(paddingDp, paddingDp, paddingDp, paddingDp);
                imgProfileAvatar.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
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
            
            View.OnClickListener selectAvatarListener = v -> {
                Intent selectImageIntent = new Intent(Intent.ACTION_GET_CONTENT);
                selectImageIntent.setType("image/*");
                startActivityForResult(Intent.createChooser(selectImageIntent, "Chọn hình ảnh đại diện từ điện thoại"), REQUEST_CODE_PICK_AVATAR);
            };

            // Set logged-in avatar style with CinePass brand red background and upload click listener
            if (panelProfileAvatarContainer != null) {
                panelProfileAvatarContainer.setCardBackgroundColor(Color.parseColor("#E11D48"));
                panelProfileAvatarContainer.setOnClickListener(selectAvatarListener);
                panelProfileAvatarContainer.setClickable(true);
            }
            if (imgProfileAvatar != null) {
                imgProfileAvatar.setOnClickListener(selectAvatarListener);
                imgProfileAvatar.setClickable(true);
                if (selectedAvatarUri != null) {
                    try {
                        imgProfileAvatar.clearColorFilter();
                        imgProfileAvatar.setPadding(0, 0, 0, 0);
                        imgProfileAvatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        imgProfileAvatar.setImageURI(selectedAvatarUri);
                    } catch (Exception e) {
                        e.printStackTrace();
                        // fallback to default avatar
                        int paddingDp = (int)(12 * getResources().getDisplayMetrics().density);
                        imgProfileAvatar.setPadding(paddingDp, paddingDp, paddingDp, paddingDp);
                        imgProfileAvatar.setImageResource(R.drawable.ic_profile);
                        imgProfileAvatar.setColorFilter(Color.parseColor("#FFFFFF"));
                        imgProfileAvatar.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                    }
                } else {
                    int paddingDp = (int)(12 * getResources().getDisplayMetrics().density);
                    imgProfileAvatar.setPadding(paddingDp, paddingDp, paddingDp, paddingDp);
                    imgProfileAvatar.setImageResource(R.drawable.ic_profile);
                    imgProfileAvatar.setColorFilter(Color.parseColor("#FFFFFF"));
                    imgProfileAvatar.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                }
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

    private void updateUserMembershipRank(User user) {
        if (user == null) return;
        if (user.points < 50) {
            user.rank = isEnglishActive ? "Ordinary Member" : "Thành viên thường";
        } else if (user.points < 120) {
            user.rank = isEnglishActive ? "Silver Member" : "Thành viên Bạc";
        } else {
            user.rank = isEnglishActive ? "Gold Member" : "Thành viên Vàng";
        }
    }

    private void saveMockUsersToPrefs() {
        try {
            android.content.SharedPreferences prefs = getSharedPreferences("CinePass_Prefs", android.content.Context.MODE_PRIVATE);
            com.google.gson.Gson gson = new com.google.gson.Gson();
            String json = gson.toJson(mockUsers);
            prefs.edit().putString("registered_users", json).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadMockUsersFromPrefs() {
        try {
            android.content.SharedPreferences prefs = getSharedPreferences("CinePass_Prefs", android.content.Context.MODE_PRIVATE);
            String json = prefs.getString("registered_users", null);
            if (json != null) {
                com.google.gson.Gson gson = new com.google.gson.Gson();
                java.lang.reflect.Type type = new com.google.gson.reflect.TypeToken<ArrayList<User>>(){}.getType();
                ArrayList<User> loaded = gson.fromJson(json, type);
                if (loaded != null && !loaded.isEmpty()) {
                    mockUsers.clear();
                    mockUsers.addAll(loaded);
                    for (User u : mockUsers) {
                        updateUserMembershipRank(u);
                    }
                    return;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (mockUsers.isEmpty()) {
            User songTung = new User("Sơn Tùng M-TP", "mtp@gmail.com", "0901234567", "12345678");
            songTung.points = 150;
            updateUserMembershipRank(songTung);
            mockUsers.add(songTung);

            User guestUser = new User("CinePass Member", "user@gmail.com", "0909998887", "password");
            guestUser.points = 80;
            updateUserMembershipRank(guestUser);
            mockUsers.add(guestUser);
            
            saveMockUsersToPrefs();
        }
    }

    // Smooth UI viewport helper swaps
    private void switchToScreen(View target) {
        layoutLogin.setVisibility(View.GONE);
        layoutRegister.setVisibility(View.GONE);
        layoutChangePassword.setVisibility(View.GONE);
        layoutAppContent.setVisibility(View.GONE);
        layoutBooking.setVisibility(View.GONE);
        if (layoutItemDetail != null) {
            layoutItemDetail.setVisibility(View.GONE);
        }
        if (layoutShowtimeSelection != null) {
            layoutShowtimeSelection.setVisibility(View.GONE);
        }
        if (layoutCinemaDetail != null) {
            layoutCinemaDetail.setVisibility(View.GONE);
        }
        if (layoutPaymentScreen != null) {
            layoutPaymentScreen.setVisibility(View.GONE);
        }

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
            ticketCurrentPage = 0;
            refreshTicketsPresentation();
        } else if (targetTab == viewTabCinemas) {
            renderCinemas();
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

        List<Ticket> userTickets = new ArrayList<>();
        if (currentUser != null) {
            for (Ticket t : bookedTickets) {
                if (t.userEmail != null && t.userEmail.equalsIgnoreCase(currentUser.email)) {
                    userTickets.add(t);
                }
            }
        }

        if (currentUser == null) {
            // Case A: Not logged in - "khi chưa đăng nhập sẽ không hiện gì cả"
            panelGuest.setVisibility(View.VISIBLE);
        } else if (userTickets.isEmpty()) {
            // Case B: Logged in, empty history - "khi đăng nhập mà người dùng chưa đặt thì cũng sẽ không hiện gì cả mà chỉ hiện bạn chưa đặt vé nào"
            panelEmpty.setVisibility(View.VISIBLE);
        } else {
            // Case C: Logged in and tickets placed successfully
            panelList.setVisibility(View.VISIBLE);
            
            // Clear existing dynamically generated views
            LinearLayout listContainer = binding.layoutTicketsListContainer;
            if (listContainer != null) {
                listContainer.removeAllViews();
                
                // 1. Add static Title
                TextView titleHeader = new TextView(this);
                titleHeader.setText(isEnglishActive ? "MY DIGITAL TICKETS" : "VÉ ĐIỆN TỬ CỦA TÔI");
                titleHeader.setTextColor(Color.WHITE);
                titleHeader.setTextSize(18);
                titleHeader.setTypeface(null, android.graphics.Typeface.BOLD);
                titleHeader.setPadding(0, 0, 0, 4);
                listContainer.addView(titleHeader);
                
                // 2. Add ticket count summary (mở rộng theo request: "số lượng vé đã đặt")
                TextView subtitleHeader = new TextView(this);
                subtitleHeader.setText(isEnglishActive ? ("Total tickets booked: " + userTickets.size()) : ("Số lượng vé đã đặt: " + userTickets.size()));
                subtitleHeader.setTextColor(Color.parseColor("#A0AEC0"));
                subtitleHeader.setTextSize(13);
                subtitleHeader.setPadding(0, 0, 0, 20);
                listContainer.addView(subtitleHeader);

                List<Ticket> reversedTickets = new ArrayList<>();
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

                // 3. Render each ticket card
                for (int i = start; i < end; i++) {
                    final Ticket ticket = reversedTickets.get(i);
                    
                    // Create custom Card for each ticket
                    MaterialCardView card = new MaterialCardView(this);
                    LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    cardLp.setMargins(0, 0, 0, 20);
                    card.setLayoutParams(cardLp);
                    card.setCardBackgroundColor(Color.parseColor("#131520"));
                    card.setCardElevation(0);
                    card.setRadius(28.0f);
                    card.setStrokeWidth(0);
                    
                    LinearLayout cardInner = new LinearLayout(this);
                    cardInner.setOrientation(LinearLayout.VERTICAL);
                    cardInner.setPadding(24, 24, 24, 24);

                    LinearLayout rowLayout = new LinearLayout(this);
                    rowLayout.setOrientation(LinearLayout.HORIZONTAL);
                    rowLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);

                    // Left Poster Column
                    MaterialCardView posterCard = new MaterialCardView(this);
                    LinearLayout.LayoutParams cardLlp = new LinearLayout.LayoutParams((int)(60 * getResources().getDisplayMetrics().density), (int)(75 * getResources().getDisplayMetrics().density));
                    cardLlp.setMargins(0, 0, 20, 0);
                    posterCard.setLayoutParams(cardLlp);
                    posterCard.setRadius((float)(8 * getResources().getDisplayMetrics().density));
                    posterCard.setStrokeWidth(0);
                    posterCard.setCardElevation(0);

                    FrameLayout posterBg = new FrameLayout(this);
                    posterBg.setBackgroundColor(Color.parseColor("#1B1D2C"));

                    ImageView posterIv = new ImageView(this);
                    posterIv.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
                    posterIv.setScaleType(ImageView.ScaleType.CENTER_CROP);

                    String cachedUrl = movieDbHelper.getResolvedUrlByTitle(ticket.movieTitle);
                    if (cachedUrl != null && !cachedUrl.isEmpty()) {
                        com.bumptech.glide.Glide.with(this)
                            .load(cachedUrl)
                            .placeholder(R.drawable.ic_ticket)
                            .error(R.drawable.ic_ticket)
                            .into(posterIv);
                    } else {
                        String origUrl = movieDbHelper.getOriginalUrlByTitle(ticket.movieTitle);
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

                    // Right text container column
                    LinearLayout textContainer = new LinearLayout(this);
                    textContainer.setOrientation(LinearLayout.VERTICAL);
                    textContainer.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

                    // Title and Status Row inside right column
                    LinearLayout titleRow = new LinearLayout(this);
                    titleRow.setOrientation(LinearLayout.HORIZONTAL);
                    titleRow.setGravity(android.view.Gravity.CENTER_VERTICAL);

                    TextView titleTv = new TextView(this);
                    titleTv.setText(ticket.movieTitle);
                    titleTv.setTextColor(Color.WHITE);
                    titleTv.setTextSize(15);
                    titleTv.setTypeface(null, android.graphics.Typeface.BOLD);
                    LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
                    titleTv.setLayoutParams(tLp);
                    titleRow.addView(titleTv);

                    TextView badgeTv = new TextView(this);
                    if (ticket.isPaid) {
                        badgeTv.setText(isEnglishActive ? "PAID" : "ĐÃ THANH TOÁN");
                    } else {
                        long elapsed = System.currentTimeMillis() - ticket.bookingTimestamp;
                        long left = (10 * 60 * 1000) - elapsed;
                        if (left < 0) left = 0;
                        long min = (left / 1000) / 60;
                        long sec = (left / 1000) % 60;
                        badgeTv.setText((isEnglishActive ? "WAITING PAYMENT (" : "CHỜ THANH TOÁN (") + String.format(java.util.Locale.US, "%02d:%02d", min, sec) + ")");
                    }
                    badgeTv.setTextSize(10);
                    badgeTv.setTypeface(null, android.graphics.Typeface.BOLD);
                    badgeTv.setPadding(10, 4, 10, 4);
                    if (ticket.isPaid) {
                        badgeTv.setTextColor(Color.parseColor("#10B981")); // Teal Green
                        badgeTv.setBackgroundColor(Color.parseColor("#1A10B981"));
                    } else {
                        badgeTv.setTextColor(Color.parseColor("#F59E0B")); // Amber Gold
                        badgeTv.setBackgroundColor(Color.parseColor("#1AF59E0B"));
                    }
                    titleRow.addView(badgeTv);
                    textContainer.addView(titleRow);

                    // Showtime Text
                    TextView timeTv = new TextView(this);
                    timeTv.setText((isEnglishActive ? "Showtime: " : "Lịch chiếu: ") + ticket.showtime);
                    timeTv.setTextColor(Color.parseColor("#CBD5E0"));
                    timeTv.setTextSize(13);
                    timeTv.setPadding(0, 10, 0, 4);
                    textContainer.addView(timeTv);

                    // Seats Text
                    TextView seatsTv = new TextView(this);
                    seatsTv.setText((isEnglishActive ? "Seats: " : "Vị trí ghế: ") + ticket.seats);
                    seatsTv.setTextColor(Color.parseColor("#CBD5E0"));
                    seatsTv.setTextSize(13);
                    seatsTv.setPadding(0, 0, 0, 4);
                    textContainer.addView(seatsTv);

                    // Subtotal Price Text
                    TextView priceTv = new TextView(this);
                    priceTv.setText((isEnglishActive ? "Total cost: " : "Tổng tiền: ") + df.format(ticket.total) + "đ");
                    priceTv.setTextColor(Color.parseColor("#E11D48"));
                    priceTv.setTextSize(13);
                    priceTv.setTypeface(null, android.graphics.Typeface.BOLD);
                    priceTv.setPadding(0, 0, 0, 4);
                    textContainer.addView(priceTv);

                    rowLayout.addView(textContainer);
                    cardInner.addView(rowLayout);

                    // Footer Hint line
                    TextView footerHint = new TextView(this);
                    footerHint.setText(ticket.isPaid ? 
                        (isEnglishActive ? "TAP TO VIEW DETAILS & TICKET QR" : "ẤN ĐỂ XEM CHI TIẾT & MÃ VÉ QR") : 
                        (isEnglishActive ? "TAP TO PROCESS PAYMENT NOW" : "ẤN ĐỂ THANH TOÁN NGAY"));
                    footerHint.setTextColor(Color.parseColor("#718096"));
                    footerHint.setTextSize(11);
                    footerHint.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
                    footerHint.setPadding(0, 12, 0, 0);

                    // Add tiny thin separator
                    View divider = new View(this);
                    LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 2);
                    divLp.setMargins(0, 16, 0, 0);
                    divider.setLayoutParams(divLp);
                    divider.setBackgroundColor(Color.parseColor("#2E303A"));
                    cardInner.addView(divider);
                    cardInner.addView(footerHint);
                    
                    card.addView(cardInner);
                    
                    // Set click action trigger
                    card.setOnClickListener(v -> showTicketDetailsDialog(ticket));
                    
                    listContainer.addView(card);
                }

                if (totalPages > 1) {
                    LinearLayout paginationLayout = new LinearLayout(this);
                    paginationLayout.setOrientation(LinearLayout.HORIZONTAL);
                    paginationLayout.setGravity(android.view.Gravity.CENTER);
                    paginationLayout.setPadding(0, 24, 0, 24);

                    Button prevBtn = new Button(this);
                    prevBtn.setText(isEnglishActive ? "Prev" : "Trang trước");
                    prevBtn.setTransformationMethod(null);
                    prevBtn.setTextColor(Color.WHITE);
                    prevBtn.setBackgroundColor(Color.parseColor("#1B1D2C"));
                    prevBtn.setTextSize(12);
                    prevBtn.setEnabled(ticketCurrentPage > 0);
                    prevBtn.setAlpha(ticketCurrentPage > 0 ? 1.0f : 0.4f);

                    TextView pageIndicatorText = new TextView(this);
                    pageIndicatorText.setTextColor(Color.WHITE);
                    pageIndicatorText.setTextSize(14);
                    pageIndicatorText.setTypeface(null, android.graphics.Typeface.BOLD);
                    pageIndicatorText.setPadding(32, 0, 32, 0);
                    pageIndicatorText.setText((isEnglishActive ? "Page " : "Trang ") + (ticketCurrentPage + 1) + " / " + totalPages);

                    Button nextBtn = new Button(this);
                    nextBtn.setText(isEnglishActive ? "Next" : "Trang tiếp");
                    nextBtn.setTransformationMethod(null);
                    nextBtn.setTextColor(Color.WHITE);
                    nextBtn.setBackgroundColor(Color.parseColor("#1B1D2C"));
                    nextBtn.setTextSize(12);
                    nextBtn.setEnabled(ticketCurrentPage < totalPages - 1);
                    nextBtn.setAlpha(ticketCurrentPage < totalPages - 1 ? 1.0f : 0.4f);

                    prevBtn.setOnClickListener(v -> {
                        ticketCurrentPage--;
                        refreshTicketsPresentation();
                    });

                    nextBtn.setOnClickListener(v -> {
                        ticketCurrentPage++;
                        refreshTicketsPresentation();
                    });

                    paginationLayout.addView(prevBtn);
                    paginationLayout.addView(pageIndicatorText);
                    paginationLayout.addView(nextBtn);

                    listContainer.addView(paginationLayout);
                }
            }
        }
    }

    private void openPaymentScreen(final Ticket ticket) {
        if (layoutPaymentScreen == null) return;
        
        switchToScreen(layoutPaymentScreen);
        
        DecimalFormat df = new DecimalFormat("#,###");
        
        binding.tvPaymentMovieTitle.setText(ticket.movieTitle);
        binding.tvPaymentShowtime.setText("Suất chiếu: " + ticket.showtime);
        binding.tvPaymentSeats.setText("Ghế ngồi: " + ticket.seats);
        if (ticket.subtotalFood > 0) {
            binding.tvPaymentPopcorn.setText("Đồ uống & bắp: Combo bỏng nước lớn (85.000đ)");
        } else {
            binding.tvPaymentPopcorn.setText("Đồ uống & bắp: Không chọn");
        }
        
        binding.tvPaymentBookingDate.setText("Ngày đặt vé: " + (ticket.bookingDate != null ? ticket.bookingDate : "--/--/---- --:--"));
        binding.tvPaymentTotalPrice.setText(df.format(ticket.total) + "đ");
        binding.tvPaymentBankMemo.setText("CP" + (ticket.orderCode != null ? ticket.orderCode.replace("CP-", "") : ""));
        
        // Compute 10 minutes hold payment deadline
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss", new java.util.Locale("vi"));
            java.util.Date deadlineDate = new java.util.Date(ticket.bookingTimestamp + 10 * 60 * 1000);
            String deadlineStr = sdf.format(deadlineDate);
            binding.tvPaymentOverallDeadline.setText(isEnglishActive ? ("Payment Deadline (10 min): " + deadlineStr) : ("Hạn thanh toán vé (10 phút): " + deadlineStr));
        } catch (Exception e) {
            binding.tvPaymentOverallDeadline.setText(isEnglishActive ? "Payment Deadline: 10 minutes from booking" : "Hạn thanh toán vé: 10 phút kể từ khi đặt");
        }
        
        // Start remaining time of the 10-minute countdown timer
        if (paymentCountDownTimer != null) {
            paymentCountDownTimer.cancel();
        }
        
        long timeElapsed = System.currentTimeMillis() - ticket.bookingTimestamp;
        long timeRemaining = (10 * 60 * 1000) - timeElapsed;
        if (timeRemaining <= 0) {
            Toast.makeText(MainActivity.this, 
                isEnglishActive ? "Payment time has expired! Redirecting to My Tickets..." : "Đã hết giờ thanh toán! Đang chuyển hướng về mục Vé của tôi...", 
                Toast.LENGTH_LONG).show();
            checkAndPruneExpiredTickets();
            switchToScreen(layoutAppContent);
            switchToTab(viewTabTickets);
            return;
        }

        binding.btnPaymentConfirmCta.setEnabled(true);
        binding.btnPaymentConfirmCta.setAlpha(1.0f);
        
        paymentCountDownTimer = new android.os.CountDownTimer(timeRemaining, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long minutes = (millisUntilFinished / 1000) / 60;
                long seconds = (millisUntilFinished / 1000) % 60;
                String tickStr = String.format(java.util.Locale.US, "%02d:%02d", minutes, seconds);
                binding.tvPaymentQrCountdown.setText(tickStr);
            }

            @Override
            public void onFinish() {
                binding.tvPaymentQrCountdown.setText(isEnglishActive ? "00:00 (EXPIRED)" : "00:00 (HẾT HẠN)");
                binding.btnPaymentConfirmCta.setEnabled(false);
                binding.btnPaymentConfirmCta.setAlpha(0.5f);
                Toast.makeText(MainActivity.this, 
                    isEnglishActive ? "Payment time has expired! Redirecting to My Tickets..." : "Đã hết giờ thanh toán! Đang chuyển hướng về mục Vé của tôi...", 
                    Toast.LENGTH_LONG).show();
                
                checkAndPruneExpiredTickets();
                switchToScreen(layoutAppContent);
                switchToTab(viewTabTickets);
            }
        };
        paymentCountDownTimer.start();
        
        // Set up click listener for confirm cta
        binding.btnPaymentConfirmCta.setOnClickListener(v -> {
            if (paymentCountDownTimer != null) {
                paymentCountDownTimer.cancel();
            }
            
            // Mark as paid
            ticket.isPaid = true;
            saveBookedTicketsToPrefs();

            // Calculate points earned (10 CP points for each ticket/seat)
            int ticketsBought = 1;
            if (ticket.seats != null && !ticket.seats.isEmpty()) {
                ticketsBought = ticket.seats.split(",").length;
            }
            int pointsEarned = ticketsBought * 10;
            
            if (currentUser != null) {
                currentUser.points += pointsEarned;
                updateUserMembershipRank(currentUser);
                saveMockUsersToPrefs();
                loadUserData();
            }
            
            // Show custom Success Dialog, plus notification chime alert ringtone
            String dialogMsg;
            if (isEnglishActive) {
                dialogMsg = "Thank you! Order " + ticket.orderCode + " has been successfully paid online via QR code.\n"
                    + (currentUser != null ? ("You earned +" + pointsEarned + " CP loyalty points! (Current points: " + currentUser.points + " CP, Rank: " + currentUser.rank + ")\n\n") : "\n")
                    + "■ Movie: " + ticket.movieTitle + "\n"
                    + "■ Showtime: " + ticket.showtime + "\n"
                    + "■ Seats: " + ticket.seats + "\n"
                    + "■ Status: TICKET CONFIRMED\n\n"
                    + "Your entrance QR ticket has been activated in My Tickets.";
            } else {
                dialogMsg = "Cảm ơn quý khách! Đơn hàng " + ticket.orderCode + " đã được thanh toán trực tuyến qua mã QR thành công.\n"
                    + (currentUser != null ? ("Bạn tích lũy thêm +" + pointsEarned + " điểm CP! (Tổng điểm hiện tại: " + currentUser.points + " CP, Hạng: " + currentUser.rank + ")\n\n") : "\n")
                    + "■ Phim: " + ticket.movieTitle + "\n"
                    + "■ Suất chiếu: " + ticket.showtime + "\n"
                    + "■ Số ghế: " + ticket.seats + "\n"
                    + "■ Trạng thái: ĐÃ XÁC NHẬN VÉ\n\n"
                    + "Mã vé QR vào phòng chiếu đã được kích hoạt thành công trong phần lịch sử vé của bạn.";
            }

            new com.google.android.material.dialog.MaterialAlertDialogBuilder(MainActivity.this)
                .setTitle(isEnglishActive ? "PAYMENT SUCCESSFUL 🎉" : "THANH TOÁN THÀNH CÔNG 🎉")
                .setMessage(dialogMsg)
                .setPositiveButton(isEnglishActive ? "View My Tickets" : "Xem vé của tôi", (dialog, which) -> {
                    switchToScreen(layoutAppContent);
                    switchToTab(viewTabTickets);
                })
                .setCancelable(false)
                .show();
                
            // Trigger a system alert ringtone sound notification simulation as requested: "vã phát thống báo đã thanh toán khi bấm vào"
            try {
                android.media.Ringtone r = android.media.RingtoneManager.getRingtone(getApplicationContext(),
                    android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION));
                if (r != null) {
                    r.play();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            
            Toast.makeText(MainActivity.this, isEnglishActive ? "NOTIFICATION: Order " + ticket.orderCode + " paid successfully!" : "THÔNG BÁO: Đơn hàng " + ticket.orderCode + " đã thanh toán xuất sắc!", Toast.LENGTH_LONG).show();
            refreshTicketsPresentation();
        });
        
        // Set up back button
        binding.btnPaymentBack.setOnClickListener(v -> {
            if (paymentCountDownTimer != null) {
                paymentCountDownTimer.cancel();
            }
            switchToScreen(layoutAppContent);
            switchToTab(viewTabTickets);
        });
    }

    private void showTicketDetailsDialog(final Ticket ticket) {
        DecimalFormat df = new DecimalFormat("#,###");
        
        if (!ticket.isPaid) {
            openPaymentScreen(ticket);
        } else {
            LinearLayout qrLayout = new LinearLayout(this);
            qrLayout.setOrientation(LinearLayout.VERTICAL);
            qrLayout.setGravity(android.view.Gravity.CENTER);
            qrLayout.setPadding(32, 32, 32, 32);
            
            TextView topInfo = new TextView(this);
            topInfo.setText("CINEBOOKING PREMIUM TICKET");
            topInfo.setTextColor(Color.parseColor("#E11D48"));
            topInfo.setTextSize(14);
            topInfo.setTypeface(null, android.graphics.Typeface.BOLD);
            topInfo.setGravity(android.view.Gravity.CENTER);
            topInfo.setPadding(0, 0, 0, 16);
            qrLayout.addView(topInfo);
            
            MaterialCardView qrCodeCard = new MaterialCardView(this);
            LinearLayout.LayoutParams qrLp = new LinearLayout.LayoutParams((int) (160 * getResources().getDisplayMetrics().density), (int) (160 * getResources().getDisplayMetrics().density));
            qrCodeCard.setLayoutParams(qrLp);
            qrCodeCard.setCardBackgroundColor(Color.WHITE);
            qrCodeCard.setRadius(12.0f);
            qrCodeCard.setStrokeWidth(0);
            
            LinearLayout qInner = new LinearLayout(this);
            qInner.setOrientation(LinearLayout.VERTICAL);
            qInner.setGravity(android.view.Gravity.CENTER);
            
            TextView qTxt = new TextView(this);
            qTxt.setText("┌─────────┐\n│  █▀▀█   │\n│  █▅▅█   │\n│  ▀▅▅▀   │\n└─────────┘\n" + ticket.orderCode);
            qTxt.setTextColor(Color.BLACK);
            qTxt.setTextSize(16);
            qTxt.setGravity(android.view.Gravity.CENTER);
            qInner.addView(qTxt);
            
            qrCodeCard.addView(qInner);
            qrLayout.addView(qrCodeCard);
            
            TextView detailsTv = new TextView(this);
            detailsTv.setText("\n■ Phim: " + ticket.movieTitle + "\n■ Suất chiếu: " + ticket.showtime + "\n■ Vị trí ghế: " + ticket.seats + "\n■ Tổng tiền: " + df.format(ticket.total) + "đ\n■ Mã đơn: " + ticket.orderCode + "\n\nQUÉT MÃ TẠI CỬA VÀO PHÒNG CHIẾU RẠP");
            detailsTv.setTextColor(Color.WHITE);
            detailsTv.setTextSize(13);
            detailsTv.setGravity(android.view.Gravity.CENTER);
            qrLayout.addView(detailsTv);
            
            new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle("CHI TIẾT VÉ ĐÃ THANH TOÁN")
                .setView(qrLayout)
                .setPositiveButton("Đóng", null)
                .show();
        }
    }

    private void showComingSoonDialog(String title, String releaseDate, String synopsis) {
        if (layoutItemDetail == null) return;
        
        String ticketSaleDate = "";
        try {
            // Formulate expected date: 5 days before releaseDate (dd/MM/yyyy)
            String[] parts = releaseDate.split("/");
            if (parts.length == 3) {
                int day = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[1]);
                int year = Integer.parseInt(parts[2]);
                day -= 5;
                if (day <= 0) {
                    day += 28;
                    month -= 1;
                    if (month <= 0) {
                        month = 12;
                        year -= 1;
                    }
                }
                ticketSaleDate = String.format("%02d/%02d/%04d", day, month, year);
            } else {
                ticketSaleDate = "Khoảng 5 ngày trước ngày chiếu";
            }
        } catch (Exception e) {
            ticketSaleDate = "Khoảng 5 ngày trước ngày chiếu";
        }

        binding.tvDetailHeaderTitle.setText("CHI TIẾT PHIM SẮP CHIẾU");
        binding.tvDetailCategoryTag.setText("SẮP CHIẾU");
        binding.tvDetailCategoryTag.setBackgroundColor(Color.parseColor("#E11D48"));
        binding.tvDetailTitle.setText(title);

        binding.tvDetailLabelRow1.setText("LỊCH CHIẾU DỰ KIẾN TRÊN TOÀN QUỐC:");
        binding.tvDetailValueRow1.setText(releaseDate);
        binding.tvDetailLabelRow2.setText("THỜI GIAN MỞ BÁN VÉ CHÍNH THỨC:");
        binding.tvDetailValueRow2.setText(ticketSaleDate + " (Dự kiến mở bán suất chiếu cực sớm cho hội viên)");

        binding.tvDetailSynopsis.setText(synopsis);
        
        binding.btnDetailAction.setVisibility(View.VISIBLE);
        binding.btnDetailAction.setText("ĐÃ HIỂU, ĐĂNG KÝ NHẬN TIN");
        binding.btnDetailAction.setOnClickListener(v -> {
            if (currentUser == null) {
                Toast.makeText(this, "Yêu cầu đăng nhập: Vui lòng đăng nhập tài khoản trước khi đăng ký nhận tin!", Toast.LENGTH_SHORT).show();
                switchToScreen(layoutLogin);
                return;
            }
            Toast.makeText(this, "Đăng ký nhận tin thành công! Chúng tôi sẽ gửi thông báo cho bạn sớm nhất.", Toast.LENGTH_SHORT).show();
        });

        setDetailBannerPoster(title, "#E11D48");

        switchToScreen(layoutItemDetail);
    }

    private void showEventDetailDialog(String title, String details, final String movieToBook) {
        if (layoutItemDetail == null) return;

        binding.tvDetailHeaderTitle.setText("CHI TIẾT SỰ KIỆN");
        binding.tvDetailCategoryTag.setText("SỰ KIỆN HOT");
        binding.tvDetailCategoryTag.setBackgroundColor(Color.parseColor("#8B5CF6"));
        binding.tvDetailTitle.setText(title);

        binding.tvDetailLabelRow1.setText("HÌNH THỨC SỰ KIỆN:");
        binding.tvDetailValueRow1.setText("CineBooking Special Live / Exclusive Run");
        binding.tvDetailLabelRow2.setText("QUÀ TẶNG KÈM THEO:");
        binding.tvDetailValueRow2.setText("Đặc quyền nhận combo vé & quà lưu niệm độc quyền!");

        binding.tvDetailSynopsis.setText(details);

        binding.btnDetailAction.setVisibility(View.VISIBLE);
        binding.btnDetailAction.setText("XEM LỊCH CHIẾU & ĐẶT VÉ NGAY");
        binding.btnDetailAction.setOnClickListener(v -> {
            showShowtimeSelectionDialog(movieToBook);
        });

        setDetailBannerPoster(title, "#4C1D95");

        switchToScreen(layoutItemDetail);
    }

    private final android.os.Handler bannerHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable bannerRunnable = new Runnable() {
        @Override
        public void run() {
            showNextBannerSlide();
            bannerHandler.postDelayed(this, 10000); // 10 seconds auto slider
        }
    };

    private void startBannerAutoSlide() {
        stopBannerAutoSlide();
        bannerHandler.postDelayed(bannerRunnable, 10000);
    }

    private void stopBannerAutoSlide() {
        bannerHandler.removeCallbacks(bannerRunnable);
    }

    private void setupBannerSlider() {
        initBannerSlides();
        displayBannerSlide(0);

        if (binding.btnBannerPrev != null) {
            binding.btnBannerPrev.setOnClickListener(v -> {
                showPrevBannerSlide();
                startBannerAutoSlide();
            });
        }

        if (binding.btnBannerNext != null) {
            binding.btnBannerNext.setOnClickListener(v -> {
                showNextBannerSlide();
                startBannerAutoSlide();
            });
        }

        if (binding.cardBigBanner != null) {
            binding.cardBigBanner.setOnClickListener(v -> {
                if (!bannerSlides.isEmpty() && currentBannerIndex >= 0 && currentBannerIndex < bannerSlides.size()) {
                    BannerSlide slide = bannerSlides.get(currentBannerIndex);
                    
                    String posterUrl = getPosterUrlFlexible(slide.movieTitleToBook);
                    String matchedTitle = parseMovieTitleFromUrl(posterUrl);
                    if (matchedTitle == null) {
                        matchedTitle = getMovieTitleByPosterUrl(posterUrl);
                    }
                    if (matchedTitle == null) {
                        matchedTitle = slide.movieTitleToBook;
                    }
                    
                    if (comingSoonMoviesList.isEmpty()) {
                        initDataLists();
                    }
                    
                    boolean isComingSoon = false;
                    ComingSoonMovie csMovie = null;
                    if (comingSoonMoviesList != null) {
                        for (ComingSoonMovie cs : comingSoonMoviesList) {
                            if (cs.title.equalsIgnoreCase(matchedTitle) || 
                                cs.title.toLowerCase().contains(matchedTitle.toLowerCase()) || 
                                matchedTitle.toLowerCase().contains(cs.title.toLowerCase())) {
                                isComingSoon = true;
                                csMovie = cs;
                                break;
                            }
                        }
                    }
                    
                    if (isComingSoon && csMovie != null) {
                        showComingSoonDialog(csMovie.title, csMovie.releaseDate, csMovie.synopsis);
                    } else {
                        showShowtimeSelectionDialog(matchedTitle);
                    }
                }
            });

            binding.cardBigBanner.setOnTouchListener(new OnSwipeTouchListener(this) {
                @Override
                public void onSwipeLeft() {
                    showNextBannerSlide();
                    startBannerAutoSlide();
                }

                @Override
                public void onSwipeRight() {
                    showPrevBannerSlide();
                    startBannerAutoSlide();
                }
            });
        }

        View d0 = findViewById(R.id.banner_dot0);
        View d1 = findViewById(R.id.banner_dot1);
        View d2 = findViewById(R.id.banner_dot2);
        View d3 = findViewById(R.id.banner_dot3);
        if (d0 != null) d0.setOnClickListener(v -> { animateBannerTransition(0); startBannerAutoSlide(); });
        if (d1 != null) d1.setOnClickListener(v -> { animateBannerTransition(1); startBannerAutoSlide(); });
        if (d2 != null) d2.setOnClickListener(v -> { animateBannerTransition(2); startBannerAutoSlide(); });
        if (d3 != null) d3.setOnClickListener(v -> { animateBannerTransition(3); startBannerAutoSlide(); });

        startBannerAutoSlide();
    }

    private void initBannerSlides() {
        bannerSlides.clear();
        bannerSlides.add(new BannerSlide(
            "NGHI LỄ LUYỆN MA XÓ ÁM ẢNH NHẤT MÀN ẢNH VIỆT",
            "MA XÓ",
            "ĐANG CHIẾU TOÀN HỆ THỐNG • 18+",
            Color.parseColor("#7F1D1D"),
            "Ma Xó"
        ));
        bannerSlides.add(new BannerSlide(
            "CƠN ÁC MỘNG VŨ TRỤ KHỦNG KHIẾP TẠI RỪNG THIÊNG",
            "PHÍ PHÔNG",
            "ĐANG CHIẾU TOÀN HỆ THỐNG • 18+",
            Color.parseColor("#064E3B"),
            "Phí Phông: Quỷ Mẫu Rừng Thiêng"
        ));
        bannerSlides.add(new BannerSlide(
            "CÂU CHUYỆN KỲ DIỆU SAY ĐẮM LÒNG NGƯỜI PHIÊN BẢN MỚI",
            "YOUR NAME",
            "ĐANG CHIẾU TOÀN HỆ THỐNG • P",
            Color.parseColor("#1E3A8A"),
            "Your Name"
        ));
        bannerSlides.add(new BannerSlide(
            "MÀN TÁI NGỘ NGOẠN MỤC CỦA CHÚ MÈO KỲ DIỆU",
            "CHÀNG MÈO MANG MŨ",
            "SẮP KHỞI CHIẾU • 15.07.2026",
            Color.parseColor("#7C2D12"),
            "CHÀNG MÈO MANG MŨ"
        ));
    }

    private void displayBannerSlide(int index) {
        if (bannerSlides.isEmpty() || index < 0 || index >= bannerSlides.size()) return;
        currentBannerIndex = index;
        BannerSlide slide = bannerSlides.get(index);

        // Retrieve the specific poster URL of the slide's movie name
        String posterUrl = getPosterUrlFlexible(slide.movieTitleToBook);
        
        // Base the names on the URL of the changing image
        String matchedTitle = parseMovieTitleFromUrl(posterUrl);
        if (matchedTitle == null) {
            matchedTitle = getMovieTitleByPosterUrl(posterUrl);
        }
        if (matchedTitle == null) {
            matchedTitle = slide.movieTitleToBook;
        }

        // Determine specific subtitles & date info for the matched movie
        String matchedGenre = slide.subTitle;
        String matchedDateInfo = slide.dateInfo;
        
        if (nowShowingMoviesList != null) {
            for (NowShowingMovie m : nowShowingMoviesList) {
                if (m.title.equalsIgnoreCase(matchedTitle)) {
                    matchedGenre = "ĐANG CHIẾU • " + m.genre;
                    matchedDateInfo = "ĐANG KHỞI CHIẾU TOÀN QUỐC";
                    break;
                }
            }
        }
        if (comingSoonMoviesList != null) {
            for (ComingSoonMovie m : comingSoonMoviesList) {
                if (m.title.equalsIgnoreCase(matchedTitle)) {
                    matchedGenre = "SẮP CHIẾU • " + m.genre;
                    matchedDateInfo = "SẮP KHỞI CHIẾU: " + m.releaseDate;
                    break;
                }
            }
        }

        if (binding.tvBannerTitle != null) {
            binding.tvBannerTitle.setText(matchedTitle.toUpperCase());
        }
        if (binding.tvBannerSubTitle != null) {
            binding.tvBannerSubTitle.setText(matchedGenre.toUpperCase());
        }
        if (binding.tvBannerDateInfoLabel != null) {
            binding.tvBannerDateInfoLabel.setText(matchedDateInfo.toUpperCase());
        }

        if (binding.imgBannerSubBg != null) {
            binding.imgBannerSubBg.setBackgroundColor(slide.colorBg);
            if (posterUrl != null && !posterUrl.isEmpty()) {
                com.bumptech.glide.Glide.with(this)
                    .load(posterUrl)
                    .centerCrop()
                    .into(binding.imgBannerSubBg);
            } else {
                binding.imgBannerSubBg.setImageResource(R.drawable.ic_ncc_logo);
            }
        }

        updateBannerIndicator(index);
    }

    private String getMovieTitleByPosterUrl(String url) {
        if (url == null || url.isEmpty() || movieDbHelper == null) return null;
        android.database.sqlite.SQLiteDatabase db = movieDbHelper.getReadableDatabase();
        if (db != null) {
            android.database.Cursor cursor = db.rawQuery(
                "SELECT " + com.ptithcm.movieproject.storage.MovieDatabaseHelper.COLUMN_TITLE + 
                " FROM " + com.ptithcm.movieproject.storage.MovieDatabaseHelper.TABLE_MOVIES + 
                " WHERE " + com.ptithcm.movieproject.storage.MovieDatabaseHelper.COLUMN_RESOLVED_URL + " = ? OR " +
                com.ptithcm.movieproject.storage.MovieDatabaseHelper.COLUMN_ORIGINAL_URL + " = ?",
                new String[]{url, url}
            );
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    String title = cursor.getString(0);
                    cursor.close();
                    return title;
                }
                cursor.close();
            }
        }
        return null;
    }

    private String parseMovieTitleFromUrl(String url) {
        if (url == null || url.isEmpty()) return null;
        String lowerUrl = url.toLowerCase();
        if (lowerUrl.contains("ma-xo") || lowerUrl.contains("ma_xo")) {
            return "Ma Xó";
        }
        if (lowerUrl.contains("phi-phong") || lowerUrl.contains("phi_phong")) {
            return "Phí Phông: Quỷ Mẫu Rừng Thiêng";
        }
        if (lowerUrl.contains("quy-nhap-trang") || lowerUrl.contains("quy_nhap_trang")) {
            return "Quỷ nhập tràng 2";
        }
        if (lowerUrl.contains("doraemon")) {
            return "Phim Điện Ảnh Doraemon: Nobita và Lâu Đài Dưới Đáy Biển";
        }
        if (lowerUrl.contains("ai-thuong-ai-men") || lowerUrl.contains("ai_thuong_ai_men")) {
            return "Ai thương ai mến";
        }
        if (lowerUrl.contains("trum-so") || lowerUrl.contains("trum_so")) {
            return "Trùm sò";
        }
        if (lowerUrl.contains("69856f050d648746621289")) {
            return "Thỏ ơi";
        }
        if (lowerUrl.contains("mvn_badonesheet")) {
            return "MICHAEL";
        }
        if (lowerUrl.contains("your_name")) {
            return "Your Name";
        }
        if (lowerUrl.contains("the_amazing_digital_circus")) {
            return "THE AMAZING DIGITAL CIRCUS: HỒI KẾT";
        }
        if (lowerUrl.contains("gohan")) {
            return "TẠM BIỆT GOHAN";
        }
        if (lowerUrl.contains("cau_chuyen_do_choi_5")) {
            return "CÂU CHUYỆN ĐỒ CHƠI 5";
        }
        if (lowerUrl.contains("mn3_henryposter")) {
            return "MINIONS & QUÁI VẬT";
        }
        if (lowerUrl.contains("the_cat_in_the_hat") || lowerUrl.contains("cat_in_the_hat")) {
            return "CHÀNG MÈO MANG MŨ";
        }
        if (lowerUrl.contains("lau-chu-hoa") || lowerUrl.contains("lau_chu_hoa")) {
            return "Lầu chú hỏa";
        }
        if (lowerUrl.contains("69f8387ca1de9923455425")) {
            return "Nghỉ hè sợ nghỉ hưu";
        }
        if (lowerUrl.contains("spider-man") || lowerUrl.contains("spider_man")) {
            return "NGƯỜI NHỆN: KHỞI ĐẦU MỚI";
        }
        if (lowerUrl.contains("470x700-fil")) {
            return "GẶP GỠ THÔNG GIA: DÂU MỚI TRÌNH LÀNG";
        }
        if (lowerUrl.contains("bsb_digital") || lowerUrl.contains("bo_sua_bay")) {
            return "BÒ SỮA BAY";
        }
        if (lowerUrl.contains("supergirl")) {
            return "SUPERGIRL";
        }
        if (lowerUrl.contains("ponyo")) {
            return "CÔ BÉ PONYO";
        }
        if (lowerUrl.contains("moana")) {
            return "HÀNH TRÌNH CỦA MOANA";
        }
        return null;
    }

    private void animateBannerTransition(final int targetIndex) {
        if (binding == null || binding.cardBigBanner == null) return;
        final View card = binding.cardBigBanner;
        
        card.animate()
            .scaleX(0.96f)
            .scaleY(0.96f)
            .alpha(0.6f)
            .setDuration(80)
            .setInterpolator(new android.view.animation.AccelerateInterpolator())
            .withEndAction(() -> {
                displayBannerSlide(targetIndex);
                card.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .alpha(1.0f)
                    .setDuration(120)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator())
                    .start();
            })
            .start();
    }

    private void showNextBannerSlide() {
        if (bannerSlides.isEmpty()) return;
        int nextIndex = (currentBannerIndex + 1) % bannerSlides.size();
        animateBannerTransition(nextIndex);
    }

    private void showPrevBannerSlide() {
        if (bannerSlides.isEmpty()) return;
        int prevIndex = (currentBannerIndex - 1 + bannerSlides.size()) % bannerSlides.size();
        animateBannerTransition(prevIndex);
    }

    private void updateBannerIndicator(int index) {
        View d0 = findViewById(R.id.banner_dot0);
        View d1 = findViewById(R.id.banner_dot1);
        View d2 = findViewById(R.id.banner_dot2);
        View d3 = findViewById(R.id.banner_dot3);

        java.util.List<View> dotsList = new java.util.ArrayList<>();
        if (d0 != null) dotsList.add(d0);
        if (d1 != null) dotsList.add(d1);
        if (d2 != null) dotsList.add(d2);
        if (d3 != null) dotsList.add(d3);

        if (dotsList.isEmpty()) return;

        for (int i = 0; i < dotsList.size(); i++) {
            View dot = dotsList.get(i);
            if (i == index) {
                dot.setBackgroundColor(Color.parseColor("#F59E0B"));
                android.view.ViewGroup.LayoutParams lp = dot.getLayoutParams();
                if (lp != null) {
                    lp.width = (int) (10 * getResources().getDisplayMetrics().density);
                    lp.height = (int) (10 * getResources().getDisplayMetrics().density);
                    dot.setLayoutParams(lp);
                }
            } else {
                dot.setBackgroundColor(Color.parseColor("#4A5568"));
                android.view.ViewGroup.LayoutParams lp = dot.getLayoutParams();
                if (lp != null) {
                    lp.width = (int) (6 * getResources().getDisplayMetrics().density);
                    lp.height = (int) (6 * getResources().getDisplayMetrics().density);
                    dot.setLayoutParams(lp);
                }
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        startBannerAutoSlide();
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopBannerAutoSlide();
    }

    // Custom touch/swipe detector for big banner
    private static class OnSwipeTouchListener implements View.OnTouchListener {
        private final android.view.GestureDetector gestureDetector;

        public OnSwipeTouchListener(android.content.Context ctx) {
            gestureDetector = new android.view.GestureDetector(ctx, new GestureListener());
        }

        @Override
        public boolean onTouch(View v, android.view.MotionEvent event) {
            return gestureDetector.onTouchEvent(event);
        }

        private final class GestureListener extends android.view.GestureDetector.SimpleOnGestureListener {
            private static final int SWIPE_THRESHOLD = 50;
            private static final int SWIPE_VELOCITY_THRESHOLD = 50;

            @Override
            public boolean onDown(android.view.MotionEvent e) {
                return true;
            }

            @Override
            public boolean onFling(android.view.MotionEvent e1, android.view.MotionEvent e2, float velocityX, float velocityY) {
                boolean result = false;
                try {
                    float diffY = e2.getY() - e1.getY();
                    float diffX = e2.getX() - e1.getX();
                    if (Math.abs(diffX) > Math.abs(diffY)) {
                        if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                            if (diffX > 0) {
                                onSwipeRight();
                            } else {
                                onSwipeLeft();
                            }
                            result = true;
                        }
                    }
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
                return result;
            }
        }

        public void onSwipeRight() {}
        public void onSwipeLeft() {}
    }

    private String getPosterUrlFlexible(String title) {
        if (movieDbHelper == null) return null;
        String url = movieDbHelper.getResolvedUrlByTitle(title);
        if (url != null && !url.isEmpty()) return url;
        
        // Try original URL next
        String origUrl = movieDbHelper.getOriginalUrlByTitle(title);
        if (origUrl != null && !origUrl.isEmpty() && (origUrl.endsWith(".jpg") || origUrl.endsWith(".png") || origUrl.contains("vcdn.cloud") || origUrl.contains("/cache/"))) {
            return origUrl;
        }

        // Substring / Case-insensitive fallback
        android.database.sqlite.SQLiteDatabase db = movieDbHelper.getReadableDatabase();
        if (db != null) {
            android.database.Cursor cursor = db.rawQuery("SELECT " + com.ptithcm.movieproject.storage.MovieDatabaseHelper.COLUMN_RESOLVED_URL + ", " + com.ptithcm.movieproject.storage.MovieDatabaseHelper.COLUMN_ORIGINAL_URL + " FROM " + com.ptithcm.movieproject.storage.MovieDatabaseHelper.TABLE_MOVIES + " WHERE LOWER(" + com.ptithcm.movieproject.storage.MovieDatabaseHelper.COLUMN_TITLE + ") LIKE ?", new String[]{"%" + title.toLowerCase().trim() + "%"});
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    String subResolved = cursor.getString(0);
                    String subOrig = cursor.getString(1);
                    if (subResolved != null && !subResolved.isEmpty()) {
                        cursor.close();
                        return subResolved;
                    }
                    if (subOrig != null && !subOrig.isEmpty() && (subOrig.endsWith(".jpg") || subOrig.endsWith(".png") || subOrig.contains("vcdn.cloud") || subOrig.contains("/cache/"))) {
                        cursor.close();
                        return subOrig;
                    }
                }
                cursor.close();
            }
        }
        return null;
    }

    private void loadStaticMoviePosters() {
        if (binding == null) return;
        
        // NOW SHOWING
        String m3Url = getPosterUrlFlexible("MA XÓ");
        if (m3Url != null && !m3Url.isEmpty() && binding.imgBookM3 != null) {
            com.bumptech.glide.Glide.with(this)
                .load(m3Url)
                .placeholder(R.drawable.ic_ticket)
                .error(R.drawable.ic_ticket)
                .into(binding.imgBookM3);
        }
        
        String m1Url = getPosterUrlFlexible("Phí Phông: Quỷ Mẫu Rừng Thiêng");
        if (m1Url != null && !m1Url.isEmpty() && binding.imgBookM1 != null) {
            com.bumptech.glide.Glide.with(this)
                .load(m1Url)
                .placeholder(R.drawable.ic_ticket)
                .error(R.drawable.ic_ticket)
                .into(binding.imgBookM1);
        }

        String m4Url = getPosterUrlFlexible("Your Name");
        if (m4Url != null && !m4Url.isEmpty() && binding.imgBookM4 != null) {
            com.bumptech.glide.Glide.with(this)
                .load(m4Url)
                .placeholder(R.drawable.ic_ticket)
                .error(R.drawable.ic_ticket)
                .into(binding.imgBookM4);
        }

        String m5Url = getPosterUrlFlexible("Phim Điện Ảnh Doraemon: Nobita và Lâu Đài Dưới Đáy Biển");
        if (m5Url != null && !m5Url.isEmpty() && binding.imgBookM5 != null) {
            com.bumptech.glide.Glide.with(this)
                .load(m5Url)
                .placeholder(R.drawable.ic_ticket)
                .error(R.drawable.ic_ticket)
                .into(binding.imgBookM5);
        }
        
        // COMING SOON
        String sc1Url = getPosterUrlFlexible("CÂU CHUYỆN ĐỒ CHƠI 5");
        if (sc1Url != null && !sc1Url.isEmpty() && binding.imgBookSc1 != null) {
            com.bumptech.glide.Glide.with(this)
                .load(sc1Url)
                .placeholder(R.drawable.ic_ticket)
                .error(R.drawable.ic_ticket)
                .into(binding.imgBookSc1);
        }
        
        String sc2Url = getPosterUrlFlexible("MINIONS & QUÁI VẬT");
        if (sc2Url != null && !sc2Url.isEmpty() && binding.imgBookSc2 != null) {
            com.bumptech.glide.Glide.with(this)
                .load(sc2Url)
                .placeholder(R.drawable.ic_ticket)
                .error(R.drawable.ic_ticket)
                .into(binding.imgBookSc2);
        }

        String sc3Url = getPosterUrlFlexible("CHÀNG MÈO MANG MŨ");
        if (sc3Url != null && !sc3Url.isEmpty() && binding.imgBookSc3 != null) {
            com.bumptech.glide.Glide.with(this)
                .load(sc3Url)
                .placeholder(R.drawable.ic_ticket)
                .error(R.drawable.ic_ticket)
                .into(binding.imgBookSc3);
        }

        String sc4Url = getPosterUrlFlexible("CÔ BÉ PONYO");
        if (sc4Url != null && !sc4Url.isEmpty() && binding.imgBookSc4 != null) {
            com.bumptech.glide.Glide.with(this)
                .load(sc4Url)
                .placeholder(R.drawable.ic_ticket)
                .error(R.drawable.ic_ticket)
                .into(binding.imgBookSc4);
        }
        populateHotMoviesSection();
    }

    private void chooseRandomHotMovies() {
        if (nowShowingMoviesList.isEmpty()) {
            initDataLists();
        }
        selectedHotMovieTitles.clear();
        List<NowShowingMovie> temp = new ArrayList<>(nowShowingMoviesList);
        java.util.Collections.shuffle(temp);
        int limit = Math.min(5, temp.size());
        for (int i = 0; i < limit; i++) {
            selectedHotMovieTitles.add(temp.get(i).title);
        }
    }

    private void populateHotMoviesSection() {
        if (binding == null || binding.llHotSectionContainer == null) return;
        binding.llHotSectionContainer.removeAllViews();

        if (selectedHotMovieTitles.isEmpty()) {
            chooseRandomHotMovies();
        }

        float density = getResources().getDisplayMetrics().density;

        for (String movieTitle : selectedHotMovieTitles) {
            // Find movie in nowShowingMoviesList
            NowShowingMovie movie = null;
            for (NowShowingMovie m : nowShowingMoviesList) {
                if (m.title.equalsIgnoreCase(movieTitle)) {
                    movie = m;
                    break;
                }
            }
            if (movie == null) continue;

            // Create MaterialCardView
            com.google.android.material.card.MaterialCardView card = new com.google.android.material.card.MaterialCardView(this);
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (int) (140 * density)
            );
            cardLp.setMargins(0, 0, 0, (int) (12 * density));
            card.setLayoutParams(cardLp);
            card.setRadius(14 * density);
            card.setStrokeWidth(0);
            card.setClickable(true);
            card.setFocusable(true);

            // FrameLayout container
            FrameLayout frame = new FrameLayout(this);
            frame.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ));

            // ImageView for poster background
            ImageView imgPoster = new ImageView(this);
            imgPoster.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ));
            imgPoster.setScaleType(ImageView.ScaleType.CENTER_CROP);

            // Load poster
            String posterUrl = getPosterUrlFlexible(movie.title);
            if (posterUrl != null && !posterUrl.isEmpty()) {
                com.bumptech.glide.Glide.with(this)
                    .load(posterUrl)
                    .centerCrop()
                    .placeholder(R.drawable.ic_ncc_logo)
                    .error(R.drawable.ic_ncc_logo)
                    .into(imgPoster);
            } else {
                imgPoster.setImageResource(R.drawable.ic_ncc_logo);
            }
            frame.addView(imgPoster);

            // Dark semi-transparent overlay View
            View overlay = new View(this);
            overlay.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ));
            overlay.setBackgroundColor(Color.parseColor("#B3000000")); // 70% dark overlay
            frame.addView(overlay);

            // LinearLayout for info texts
            LinearLayout textContainer = new LinearLayout(this);
            textContainer.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ));
            textContainer.setOrientation(LinearLayout.VERTICAL);
            textContainer.setGravity(android.view.Gravity.CENTER);
            textContainer.setPadding((int)(16 * density), (int)(12 * density), (int)(16 * density), (int)(12 * density));

            // Dynamic Genre/Tag text
            TextView tvGenre = new TextView(this);
            tvGenre.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            String genreText = (movie.genre != null) ? movie.genre.toUpperCase() : "PHIM HOT";
            tvGenre.setText(genreText);
            tvGenre.setTextColor(Color.parseColor("#EF4444")); // Crimson accent
            tvGenre.setTextSize(13);
            tvGenre.setTypeface(null, android.graphics.Typeface.BOLD);
            textContainer.addView(tvGenre);

            // Movie Title text
            TextView tvTitle = new TextView(this);
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            titleLp.setMargins(0, (int)(4 * density), 0, 0);
            tvTitle.setLayoutParams(titleLp);
            String titleText = (movie.title != null) ? movie.title.toUpperCase() : "CHƯA CÓ TIÊU ĐỀ";
            tvTitle.setText(titleText);
            tvTitle.setTextColor(Color.WHITE);
            tvTitle.setTextSize(17);
            tvTitle.setGravity(android.view.Gravity.CENTER);
            tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
            textContainer.addView(tvTitle);

            // Subtitle text
            TextView tvSub = new TextView(this);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            subLp.setMargins(0, (int)(6 * density), 0, 0);
            tvSub.setLayoutParams(subLp);
            tvSub.setText("ĐẶT VÉ SUẤT CHIẾU NGAY");
            tvSub.setTextColor(Color.parseColor("#94A3B8")); // slate gray
            tvSub.setTextSize(11);
            textContainer.addView(tvSub);

            frame.addView(textContainer);
            card.addView(frame);

            // Click listener
            final String finalMovieTitle = movie.title;
            card.setOnClickListener(v -> showShowtimeSelectionDialog(finalMovieTitle));

            binding.llHotSectionContainer.addView(card);
        }
    }

    private void showViewAllDialog(String titleStr, String type) {
        if (nowShowingMoviesList.isEmpty()) {
            initDataLists();
        }

        final android.app.Dialog dialog = new android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.setCancelable(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0F111E"));
        root.setPadding(32, 64, 32, 32);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(android.view.Gravity.CENTER_VERTICAL);
        header.setPadding(0, 0, 0, 32);

        // A beautiful Back Button with a left-pointing arrow
        TextView backBtn = new TextView(this);
        backBtn.setText("←");
        backBtn.setTextColor(Color.WHITE);
        backBtn.setTextSize(24);
        backBtn.setTypeface(null, android.graphics.Typeface.BOLD);
        backBtn.setPadding(0, 16, 24, 16);
        backBtn.setFocusable(true);
        backBtn.setClickable(true);
        backBtn.setOnClickListener(v -> dialog.dismiss());
        header.addView(backBtn);

        TextView title = new TextView(this);
        title.setText(titleStr.toUpperCase());
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
        title.setLayoutParams(titleLp);
        header.addView(title);

        // Thể loại (Genre) selection button
        final Button genreBtn = new Button(this);
        genreBtn.setText("Thể loại ▼");
        genreBtn.setTransformationMethod(null);
        genreBtn.setTextColor(Color.WHITE);
        genreBtn.setBackgroundColor(Color.parseColor("#1B1D2C"));
        genreBtn.setTextSize(12);
        LinearLayout.LayoutParams genreLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, (int) (38 * getResources().getDisplayMetrics().density));
        genreBtn.setLayoutParams(genreLp);
        genreBtn.setVisibility((type.equals("NOW_SHOWING") || type.equals("COMING_SOON")) ? View.VISIBLE : View.GONE);
        header.addView(genreBtn);

        root.addView(header);

        final List<Object> sourceList = new ArrayList<>();
        if (type.equals("NOW_SHOWING")) {
            sourceList.addAll(nowShowingMoviesList);
        } else if (type.equals("COMING_SOON")) {
            sourceList.addAll(comingSoonMoviesList);
        } else {
            sourceList.addAll(promotionsList);
        }

        final List<Object> currentDisplayList = new ArrayList<>(sourceList);
        final String[] selectedGenre = {"Tất cả"};

        final int ITEMS_PER_PAGE = 5;
        final int[] totalItems = { currentDisplayList.size() };
        final int[] totalPages = { (int) Math.ceil((double) totalItems[0] / ITEMS_PER_PAGE) };
        final int[] currentPage = { 0 };

        final android.widget.ScrollView scrollView = new android.widget.ScrollView(this);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f);
        scrollView.setLayoutParams(scrollLp);
        scrollView.setVerticalScrollBarEnabled(false);

        final LinearLayout listContainer = new LinearLayout(this);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        scrollView.addView(listContainer);
        root.addView(scrollView);

        // Pagination layout controls
        LinearLayout paginationLayout = new LinearLayout(this);
        paginationLayout.setOrientation(LinearLayout.HORIZONTAL);
        paginationLayout.setGravity(android.view.Gravity.CENTER);
        paginationLayout.setPadding(0, 16, 0, 8);

        final Button prevBtn = new Button(this);
        prevBtn.setText("Trang trước");
        prevBtn.setTransformationMethod(null);
        prevBtn.setTextColor(Color.WHITE);
        prevBtn.setBackgroundColor(Color.parseColor("#1B1D2C"));
        prevBtn.setTextSize(12);

        final TextView pageIndicatorText = new TextView(this);
        pageIndicatorText.setTextColor(Color.WHITE);
        pageIndicatorText.setTextSize(14);
        pageIndicatorText.setTypeface(null, android.graphics.Typeface.BOLD);
        pageIndicatorText.setPadding(32, 0, 32, 0);

        final Button nextBtn = new Button(this);
        nextBtn.setText("Trang tiếp");
        nextBtn.setTransformationMethod(null);
        nextBtn.setTextColor(Color.WHITE);
        nextBtn.setBackgroundColor(Color.parseColor("#1B1D2C"));
        nextBtn.setTextSize(12);

        paginationLayout.addView(prevBtn);
        paginationLayout.addView(pageIndicatorText);
        paginationLayout.addView(nextBtn);
        root.addView(paginationLayout);

        final Runnable renderPage = new Runnable() {
            @Override
            public void run() {
                listContainer.removeAllViews();
                int start = currentPage[0] * ITEMS_PER_PAGE;
                int end = Math.min(start + ITEMS_PER_PAGE, totalItems[0]);

                pageIndicatorText.setText("Trang " + (currentPage[0] + 1) + " / " + Math.max(totalPages[0], 1));
                prevBtn.setEnabled(currentPage[0] > 0);
                nextBtn.setEnabled(currentPage[0] < totalPages[0] - 1);
                prevBtn.setAlpha(currentPage[0] > 0 ? 1.0f : 0.4f);
                nextBtn.setAlpha(currentPage[0] < totalPages[0] - 1 ? 1.0f : 0.4f);

                for (int i = start; i < end; i++) {
                    Object rawItem = currentDisplayList.get(i);
                    if (rawItem instanceof NowShowingMovie) {
                        final NowShowingMovie item = (NowShowingMovie) rawItem;
                        
                        MaterialCardView card = new MaterialCardView(MainActivity.this);
                        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                        cardLp.setMargins(0, 0, 0, 20);
                        card.setLayoutParams(cardLp);
                        card.setCardBackgroundColor(Color.parseColor("#131520"));
                        card.setCardElevation(0);
                        card.setRadius(24.0f);
                        card.setStrokeWidth(0);

                        LinearLayout cardInner = new LinearLayout(MainActivity.this);
                        cardInner.setOrientation(LinearLayout.HORIZONTAL);
                        cardInner.setPadding(16, 16, 16, 16);
                        cardInner.setGravity(android.view.Gravity.CENTER_VERTICAL);

                        // Image card on left
                        MaterialCardView imgCard = new MaterialCardView(MainActivity.this);
                        LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams((int)(80 * getResources().getDisplayMetrics().density), (int)(100 * getResources().getDisplayMetrics().density));
                        imgCard.setLayoutParams(imgLp);
                        imgCard.setRadius((float)(12 * getResources().getDisplayMetrics().density));
                        imgCard.setStrokeWidth(0);
                        imgCard.setCardElevation(0);

                        FrameLayout imgBg = new FrameLayout(MainActivity.this);
                        imgBg.setBackgroundColor(Color.parseColor("#1A1D2D"));

                        ImageView posterImageView = new ImageView(MainActivity.this);
                        FrameLayout.LayoutParams posterLp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
                        posterImageView.setLayoutParams(posterLp);
                        posterImageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        
                        String posterUrl = getPosterUrlFlexible(item.title);
                        if (posterUrl != null && !posterUrl.isEmpty()) {
                            com.bumptech.glide.Glide.with(MainActivity.this)
                                .load(posterUrl)
                                .placeholder(R.drawable.ic_ticket)
                                .error(R.drawable.ic_ticket)
                                .into(posterImageView);
                        } else {
                            posterImageView.setImageResource(R.drawable.ic_ticket);
                            posterImageView.setColorFilter(Color.WHITE);
                            posterImageView.setPadding(32, 32, 32, 32);
                        }

                        imgBg.addView(posterImageView);
                        imgCard.addView(imgBg);
                        cardInner.addView(imgCard);

                        // Text content layout on right
                        LinearLayout infoLayout = new LinearLayout(MainActivity.this);
                        infoLayout.setOrientation(LinearLayout.VERTICAL);
                        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
                        infoLp.setMargins((int)(16 * getResources().getDisplayMetrics().density), 0, 0, 0);
                        infoLayout.setLayoutParams(infoLp);

                        TextView mTitle = new TextView(MainActivity.this);
                        mTitle.setText(item.title);
                        mTitle.setTextColor(Color.WHITE);
                        mTitle.setTextSize(16);
                        mTitle.setTypeface(null, android.graphics.Typeface.BOLD);
                        infoLayout.addView(mTitle);

                        TextView mGenre = new TextView(MainActivity.this);
                        mGenre.setText(isEnglishActive ? ("Genre: " + item.genre) : ("Thể loại: " + item.genre));
                        mGenre.setTextColor(Color.parseColor("#A0AEC0"));
                        mGenre.setTextSize(12);
                        mGenre.setPadding(0, 4, 0, 10);
                        infoLayout.addView(mGenre);

                        TextView mActionHint = new TextView(MainActivity.this);
                        mActionHint.setText(isEnglishActive ? "■ TAP TO SELECT SHOWTIME & BOOK" : "■ BẤM ĐỂ CHỌN NGÀY & ĐẶT VÉ ");
                        mActionHint.setTextColor(Color.parseColor("#E11D48"));
                        mActionHint.setTextSize(11);
                        mActionHint.setTypeface(null, android.graphics.Typeface.BOLD);
                        infoLayout.addView(mActionHint);

                        cardInner.addView(infoLayout);
                        card.addView(cardInner);

                        card.setOnClickListener(v -> {
                            dialog.dismiss();
                            showShowtimeSelectionDialog(item.title);
                        });

                        listContainer.addView(card);
                    } else if (rawItem instanceof ComingSoonMovie) {
                        final ComingSoonMovie item = (ComingSoonMovie) rawItem;

                        MaterialCardView card = new MaterialCardView(MainActivity.this);
                        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                        cardLp.setMargins(0, 0, 0, 20);
                        card.setLayoutParams(cardLp);
                        card.setCardBackgroundColor(Color.parseColor("#131520"));
                        card.setCardElevation(0);
                        card.setRadius(24.0f);
                        card.setStrokeWidth(0);

                        LinearLayout cardInner = new LinearLayout(MainActivity.this);
                        cardInner.setOrientation(LinearLayout.HORIZONTAL);
                        cardInner.setPadding(16, 16, 16, 16);
                        cardInner.setGravity(android.view.Gravity.CENTER_VERTICAL);

                        // Image card on left
                        MaterialCardView imgCard = new MaterialCardView(MainActivity.this);
                        LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams((int)(80 * getResources().getDisplayMetrics().density), (int)(100 * getResources().getDisplayMetrics().density));
                        imgCard.setLayoutParams(imgLp);
                        imgCard.setRadius((float)(12 * getResources().getDisplayMetrics().density));
                        imgCard.setStrokeWidth(0);
                        imgCard.setCardElevation(0);

                        FrameLayout imgBg = new FrameLayout(MainActivity.this);
                        imgBg.setBackgroundColor(Color.parseColor("#1A1D2D"));

                        ImageView posterImageView = new ImageView(MainActivity.this);
                        FrameLayout.LayoutParams posterLp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
                        posterImageView.setLayoutParams(posterLp);
                        posterImageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

                        String posterUrl = getPosterUrlFlexible(item.title);
                        if (posterUrl != null && !posterUrl.isEmpty()) {
                            com.bumptech.glide.Glide.with(MainActivity.this)
                                .load(posterUrl)
                                .placeholder(R.drawable.ic_ticket)
                                .error(R.drawable.ic_ticket)
                                .into(posterImageView);
                        } else {
                            posterImageView.setImageResource(R.drawable.ic_ticket);
                            posterImageView.setColorFilter(Color.WHITE);
                            posterImageView.setPadding(32, 32, 32, 32);
                        }

                        imgBg.addView(posterImageView);
                        imgCard.addView(imgBg);
                        cardInner.addView(imgCard);

                        // Text content layout on right
                        LinearLayout infoLayout = new LinearLayout(MainActivity.this);
                        infoLayout.setOrientation(LinearLayout.VERTICAL);
                        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
                        infoLp.setMargins((int)(16 * getResources().getDisplayMetrics().density), 0, 0, 0);
                        infoLayout.setLayoutParams(infoLp);

                        TextView mTitle = new TextView(MainActivity.this);
                        mTitle.setText(item.title);
                        mTitle.setTextColor(Color.WHITE);
                        mTitle.setTextSize(16);
                        mTitle.setTypeface(null, android.graphics.Typeface.BOLD);
                        infoLayout.addView(mTitle);

                        TextView mDateText = new TextView(MainActivity.this);
                        mDateText.setText(isEnglishActive ? ("Release: " + item.releaseDate) : ("Ra mắt: " + item.releaseDate));
                        mDateText.setTextColor(Color.parseColor("#F59E0B"));
                        mDateText.setTextSize(12);
                        mDateText.setTypeface(null, android.graphics.Typeface.BOLD);
                        mDateText.setPadding(0, 4, 0, 2);
                        infoLayout.addView(mDateText);

                        TextView mGenre = new TextView(MainActivity.this);
                        mGenre.setText(isEnglishActive ? ("Genre: " + item.genre) : ("Thể loại: " + item.genre));
                        mGenre.setTextColor(Color.parseColor("#A0AEC0"));
                        mGenre.setTextSize(11);
                        mGenre.setPadding(0, 0, 0, 8);
                        infoLayout.addView(mGenre);

                        TextView mActionHint = new TextView(MainActivity.this);
                        mActionHint.setText(isEnglishActive ? "■ TAP TO VIEW SYSTEM SYNOPSIS" : "■ BẤM ĐỂ XEM CHI TIẾT THÔNG TIN ");
                        mActionHint.setTextColor(Color.parseColor("#91A3B8"));
                        mActionHint.setTextSize(11);
                        mActionHint.setTypeface(null, android.graphics.Typeface.BOLD);
                        infoLayout.addView(mActionHint);

                        cardInner.addView(infoLayout);
                        card.addView(cardInner);

                        card.setOnClickListener(v -> {
                            dialog.dismiss();
                            showComingSoonDialog(item.title, item.releaseDate, item.synopsis);
                        });

                        listContainer.addView(card);
                    } else if (rawItem instanceof Promotion) {
                        final Promotion item = (Promotion) rawItem;

                        MaterialCardView card = new MaterialCardView(MainActivity.this);
                        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                        cardLp.setMargins(0, 0, 0, 20);
                        card.setLayoutParams(cardLp);
                        card.setCardBackgroundColor(Color.parseColor("#131520"));
                        card.setCardElevation(0);
                        card.setRadius(24.0f);
                        card.setStrokeWidth(0);

                        LinearLayout cardInner = new LinearLayout(MainActivity.this);
                        cardInner.setOrientation(LinearLayout.HORIZONTAL);
                        cardInner.setPadding(16, 16, 16, 16);
                        cardInner.setGravity(android.view.Gravity.CENTER_VERTICAL);

                        MaterialCardView imgCard = new MaterialCardView(MainActivity.this);
                        LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams((int)(80 * getResources().getDisplayMetrics().density), (int)(100 * getResources().getDisplayMetrics().density));
                        imgCard.setLayoutParams(imgLp);
                        imgCard.setRadius((float)(12 * getResources().getDisplayMetrics().density));
                        imgCard.setStrokeWidth(0);
                        imgCard.setCardElevation(0);

                        FrameLayout imgBg = new FrameLayout(MainActivity.this);
                        imgBg.setBackgroundColor(Color.parseColor("#7C2D12"));

                        ImageView imgIcon = new ImageView(MainActivity.this);
                        FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
                        imgIcon.setLayoutParams(iconLp);

                        // Nạp ảnh banner từ thư mục events
                        int resId = getResources().getIdentifier(item.imageResName, "drawable", getPackageName());
                        if (resId != 0) {
                            imgIcon.setImageResource(resId);
                            imgIcon.setScaleType(ImageView.ScaleType.CENTER_CROP);
                            imgIcon.setPadding(0, 0, 0, 0);
                        } else {
                            imgIcon.setImageResource(R.drawable.ic_gift);
                            imgIcon.setColorFilter(Color.WHITE);
                            imgIcon.setPadding(32, 32, 32, 32);
                        }

                        imgBg.addView(imgIcon);
                        imgCard.addView(imgBg);
                        cardInner.addView(imgCard);

                        LinearLayout infoLayout = new LinearLayout(MainActivity.this);
                        infoLayout.setOrientation(LinearLayout.VERTICAL);
                        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
                        infoLp.setMargins((int)(16 * getResources().getDisplayMetrics().density), 0, 0, 0);
                        infoLayout.setLayoutParams(infoLp);

                        TextView pTitle = new TextView(MainActivity.this);
                        pTitle.setText(item.title);
                        pTitle.setTextColor(Color.WHITE);
                        pTitle.setTextSize(15);
                        pTitle.setTypeface(null, android.graphics.Typeface.BOLD);
                        infoLayout.addView(pTitle);

                        TextView pSummary = new TextView(MainActivity.this);
                        pSummary.setText(item.summary);
                        pSummary.setTextColor(Color.parseColor("#CBD5E0"));
                        pSummary.setTextSize(12);
                        pSummary.setPadding(0, 4, 0, 8);
                        infoLayout.addView(pSummary);

                        TextView pActionHint = new TextView(MainActivity.this);
                        pActionHint.setText("■ BẤM ĐỂ XEM CHI TIẾT KHUYẾN MÃI");
                        pActionHint.setTextColor(Color.parseColor("#10B981"));
                        pActionHint.setTextSize(11);
                        pActionHint.setTypeface(null, android.graphics.Typeface.BOLD);
                        infoLayout.addView(pActionHint);

                        cardInner.addView(infoLayout);
                        card.addView(cardInner);

                        card.setOnClickListener(v -> {
                            dialog.dismiss();
                            showPromoDialog(item); // Gọi hàm mới truyền đối tượng đầy đủ
                        });

                        listContainer.addView(card);
                    }
                }
            }
        };

        final Runnable updateFilter = new Runnable() {
            @Override
            public void run() {
                currentDisplayList.clear();
                for (Object item : sourceList) {
                    if (selectedGenre[0].equals("Tất cả")) {
                        currentDisplayList.add(item);
                    } else {
                        String genreStr = "";
                        if (item instanceof NowShowingMovie) genreStr = ((NowShowingMovie) item).genre;
                        else if (item instanceof ComingSoonMovie) genreStr = ((ComingSoonMovie) item).genre;
                        if (genreStr.toLowerCase().contains(selectedGenre[0].toLowerCase())) {
                            currentDisplayList.add(item);
                        }
                    }
                }
                totalItems[0] = currentDisplayList.size();
                totalPages[0] = (int) Math.ceil((double) totalItems[0] / ITEMS_PER_PAGE);
                currentPage[0] = 0;
                renderPage.run();
            }
        };

        genreBtn.setOnClickListener(v -> {
            android.widget.PopupMenu popup = new android.widget.PopupMenu(MainActivity.this, genreBtn);
            popup.getMenu().add("Tất cả");

            java.util.Set<String> uniqueGenres = new java.util.TreeSet<>();
            for (Object item : sourceList) {
                String g = null;
                if (item instanceof NowShowingMovie) g = ((NowShowingMovie) item).genre;
                if (item instanceof ComingSoonMovie) g = ((ComingSoonMovie) item).genre;
                if (g != null) {
                    for (String part : g.split(",")) {
                        uniqueGenres.add(part.trim());
                    }
                }
            }
            for (String g : uniqueGenres) {
                popup.getMenu().add(g);
            }
            popup.setOnMenuItemClickListener(menuItem -> {
                selectedGenre[0] = menuItem.getTitle().toString();
                genreBtn.setText(selectedGenre[0] + " ▼");
                updateFilter.run();
                return true;
            });
            popup.show();
        });

        prevBtn.setOnClickListener(v -> {
            if (currentPage[0] > 0) {
                currentPage[0]--;
                renderPage.run();
                scrollView.post(() -> scrollView.fullScroll(android.view.View.FOCUS_UP));
            }
        });

        nextBtn.setOnClickListener(v -> {
            if (currentPage[0] < totalPages[0] - 1) {
                currentPage[0]++;
                renderPage.run();
                scrollView.post(() -> scrollView.fullScroll(android.view.View.FOCUS_UP));
            }
        });

        // Run initial render
        renderPage.run();

        dialog.setContentView(root);
        dialog.show();
    }

    private void initDataLists() {
        if (movieDbHelper == null) {
            movieDbHelper = new com.ptithcm.movieproject.storage.MovieDatabaseHelper(this);
        }

        // Always clear all movies to guarantee that deleted movies are completely removed
        movieDbHelper.clearAllMovies();
        android.database.sqlite.SQLiteDatabase db = movieDbHelper.getWritableDatabase();
        android.database.Cursor cursor;
        boolean isEmpty = true;

        if (isEmpty) {
            android.util.Log.d("MainActivity", "Initializing Movies Database with requested items...");
            
            // NOW SHOWING (11 movies)
            movieDbHelper.insertOrUpdateMovie(
                "Ma Xó", 
                "Kinh dị, Thần thoại", 
                "T18", 
                "Trong cái nghèo cùng cực và nỗi sợ mất con sau một lần sảy thai, cuộc sống của vợ chồng Phú và Thảo (đang mang thai) trở nên tăm tối hơn bao giờ hết khi bà Thuận (mẹ Phú) qua đời vì không có tiền chữa bệnh. Giữa lúc tuyệt vọng, Thảo nghe lời bà Tánh – một người hàng xóm làm nghề cúng – quyết định thực hiện nghi thức thỉnh “vong cô hồn” về làm ma xó để trấn giữ ngôi nhà và bảo vệ thai nhi. Khi thực thể trong xó nhà bắt đầu \"đòi nợ\", Thảo mới bàng hoàng nhận ra: thứ cô rước về để bảo vệ gia đình, thực chất là một cơn ác mộng không có đường lui.\n" +
                        "\n" +
                        "Xem thêm tại: https://www.galaxycine.vn/dat-ve/ma-xo/",
                "https://moveek.com/phim/ma-xo/",
                null,
                "NOW_SHOWING"
            );
            movieDbHelper.insertOrUpdateMovie(
                "Phí Phông: Quỷ Mẫu Rừng Thiêng",
                "Kinh dị, Giật gân",
                "T18",
                "Chuyện phim theo chân hai anh em Còn (Kiều Minh Tuấn) và Dương (Đoàn Minh Anh) - hai pháp sự tập sự lên núi cứu người mẹ đang bị lời nguyền “Phí Phông” đánh gục. Cùng lúc đó, trong bản sâu cũng xảy ra nhiều cái chết ghê rợn. Mọi nghi ngờ đổ dồn về hai mẹ con Mon (Diệp Bảo Ngọc) và Lua (Nina Nutthacha Padovan), những người mang đặc tính y hệt “Phí Phông”: xinh đẹp, làn da trắng và chỉ di truyền từ mẹ sang con. Thế nhưng, vẫn còn những bí mật động trời bị chôn vùi trong chốn rừng thiêng nước độc, cuốn hai anh em Còn và Dương vào cuộc truy lùng “Phí Phông” không hồi kết.\n" +
                        "\n" +
                        "Xem thêm tại: https://www.galaxycine.vn/phim/phi-phong-quy-mau-rung-thieng/",
                "https://moveek.com/phim/phi-phong-quy-mau-rung-thieng/",
                null,
                "NOW_SHOWING"
            );
            movieDbHelper.insertOrUpdateMovie(
                "Quỷ nhập tràng 2",
                "Kinh dị, Hài hước",
                "T18",
                    "Tiếp nối câu chuyện kinh hoàng từ phần đầu, bộ phim theo chân Phong — một thanh niên vô tình bị hồn ma nhập vào người sau chuyến thăm nghĩa địa vùng ven đô. Lần này, vong hồn mạnh hơn, ranh mãnh hơn và nguy hiểm hơn gấp bội. Gia đình Phong tìm đến thầy pháp nổi tiếng nhưng nghi lễ trục xuất lại vô tình mở ra cánh cổng dẫn đến thế giới âm phần. Xen giữa những pha kinh dị rợn người là những tình huống dở khóc dở cười khi hồn ma cố gắng thích nghi với cuộc sống hiện đại. Bộ phim khai thác sâu hơn về nguồn gốc của lời nguyền và hé lộ bí ẩn chưa từng được tiết lộ trong phần trước.",                "https://moveek.com/phim/quy-nhap-trang-2/",
                null,
                "NOW_SHOWING"
            );
            movieDbHelper.insertOrUpdateMovie(
                "Phim Điện Ảnh Doraemon: Nobita và Lâu Đài Dưới Đáy Biển",
                "Hoạt hình, Phiêu lưu, Gia đình",
                "P",
                    "Bản làm mới hoành tráng của tác phẩm kinh điển được hàng triệu khán giả yêu mến. Nhóm bạn Nobita, Doraemon, Shizuka, Suneo và Jaian bắt đầu hành trình phiêu lưu xuống đáy đại dương sâu thẳm sau khi phát hiện tín hiệu bí ẩn phát ra từ lòng biển. Dưới đó, họ tìm thấy một vương quốc nguy nga tráng lệ với kiến trúc kỳ vĩ vượt xa trí tưởng tượng của con người. Thế nhưng, vương quốc này lại đang đứng trước nguy cơ diệt vong vì một hiểm họa rình rập từ bên trong. Nobita và những người bạn phải dùng hết tài trí cùng những bảo bối thần kỳ của Doraemon để cứu lấy nền văn minh dưới đáy biển khỏi sự sụp đổ.",                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/p/o/poster_doraemon_movie_2026_g_c.jpg",
                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/p/o/poster_doraemon_movie_2026_g_c.jpg",
                "NOW_SHOWING"
            );
            movieDbHelper.insertOrUpdateMovie(
                "Ai thương ai mến",
                "Đồng tính, Tâm lý, Tình cảm",
                "T16",
                    "Bộ phim tâm lý tình cảm sâu lắng kể về Minh — một chàng trai trẻ đang phải giấu kín tình cảm của mình trước áp lực của gia đình và xã hội. Cuộc sống của anh thay đổi hoàn toàn khi gặp Khoa, một nhiếp ảnh gia tự do với tâm hồn tự do và phóng khoáng. Giữa những khoảnh khắc chạm nhau tưởng như tình cờ, cả hai dần nhận ra rằng họ đang cùng nhau lấp đầy những khoảng trống mà bấy lâu nay không ai hiểu được. Phim khéo léo đặt câu hỏi về định nghĩa của tình yêu, sự dũng cảm khi sống thật với chính mình và cái giá của hạnh phúc trong một xã hội đầy định kiến.",                "https://moveek.com/phim/ai-thuong-ai-men/",
                null,
                "NOW_SHOWING"
            );
            movieDbHelper.insertOrUpdateMovie(
                "Trùm sò",
                "Hài hước, Gia đình",
                "P",
                    "Sò — biệt danh của một tay chợ trời nổi tiếng khắp vùng với tài buôn bán và... chặt chém không ai bằng. Mọi chuyện bắt đầu rối tung khi Sò vô tình nhận một kiện hàng không rõ nguồn gốc chứa bên trong thứ mà cả băng đảng lẫn cảnh sát đều đang truy tìm ráo riết. Từ đó, cuộc sống yên bình của anh chàng này trở thành chuỗi ngày chạy trốn đầy hài hước và éo le. Phim pha trộn khéo léo giữa yếu tố hành động và hài hước dân gian đặc trưng, mang đến những tràng cười sảng khoái xen lẫn những tình huống căng thẳng không kém phần hấp dẫn.",                "https://moveek.com/phim/trum-so/",
                null,
                "NOW_SHOWING"
            );
            movieDbHelper.insertOrUpdateMovie(
                "Thỏ ơi",
                "Hoạt hình, Hài hước",
                "P",
                    "Bạch Thỏ — chú thỏ trắng tinh nghịch sống trong khu rừng màu sắc rực rỡ cùng những người bạn thú vị — một ngày nọ phát hiện ra con đường dẫn đến Vùng Đất Bị Lãng Quên, nơi những giấc mơ của mọi loài vật bị cất giữ. Hành trình tìm lại giấc mơ của mình đưa Bạch Thỏ qua nhiều thử thách hài hước và cảm động. Dọc đường, chú kết bạn với Nhím Gai khó tính, Cáo Cửu ranh mãnh và Rùa Già chậm chạp nhưng đầy khôn ngoan. Bộ phim hoạt hình sống động dành cho cả gia đình với thông điệp ý nghĩa về tình bạn, lòng dũng cảm và giá trị của ước mơ.",                "https://cdn.moveek.com/storage/media/cache/tall/69856f050d648746621289.jpg",
                "https://cdn.moveek.com/storage/media/cache/tall/69856f050d648746621289.jpg",
                "NOW_SHOWING"
            );
            movieDbHelper.insertOrUpdateMovie(
                "MICHAEL",
                "Tiểu sử, Âm nhạc",
                "T13",
                    "Tác phẩm điện ảnh tiểu sử quy mô lớn tái hiện toàn bộ cuộc đời đầy thăng trầm của Michael Jackson — ông vua nhạc Pop vĩ đại nhất mọi thời đại. Từ tuổi thơ bị bao phủ bởi bóng tối của người cha khắc nghiệt, những ngày tháng tỏa sáng rực rỡ cùng The Jackson 5, cho đến hành trình chinh phục thế giới đơn độc với những album huyền thoại như Thriller và Bad. Bộ phim không né tránh những mảng tối trong cuộc đời ông — những tranh cãi, những vụ kiện và nỗi cô đơn của một thiên tài bị cả thế giới soi xét. Đây là câu chuyện về một con người, một huyền thoại và di sản âm nhạc bất tử mà ông để lại cho nhân loại.",                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/m/v/mvn_badonesheet_700x1000.jpg",
                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/m/v/mvn_badonesheet_700x1000.jpg",
                "NOW_SHOWING"
            );
            movieDbHelper.insertOrUpdateMovie(
                "Your Name",
                "Hoạt hình, Lãng mạn, Viễn tưởng",
                "P",
                    "Mitsuha — một cô gái sống ở thị trấn nhỏ miền núi — luôn mơ ước được sống ở thành phố Tokyo tấp nập. Taki — một chàng trai Tokyo — cũng thỉnh thoảng mơ thấy mình sống cuộc đời của một cô gái ở vùng quê yên tĩnh. Kỳ lạ thay, đây không phải giấc mơ bình thường — họ đang thực sự hoán đổi cơ thể cho nhau theo những buổi sáng ngẫu nhiên. Khi cả hai nhận ra điều đang xảy ra và bắt đầu để lại tin nhắn cho nhau, sợi dây kết nối vô hình dần hình thành. Nhưng khi Taki cố tìm Mitsuha trong thực tế, anh phát hiện ra sự thật choáng váng thay đổi mọi thứ. Một tác phẩm hoạt hình Nhật Bản lay động trái tim hàng triệu người trên toàn thế giới.",                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/image/c5f0a1eff4c394a251036189ccddaacd/y/o/your_name_localized_adaptation_social_470_x_700.jpg",
                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/image/c5f0a1eff4c394a251036189ccddaacd/y/o/your_name_localized_adaptation_social_470_x_700.jpg",
                "NOW_SHOWING"
            );
            movieDbHelper.insertOrUpdateMovie(
                "THE AMAZING DIGITAL CIRCUS: HỒI KẾT",
                "Hoạt hình, Viễn tưởng",
                "P",
                    "Pomni — một cô gái trẻ — đột nhiên tỉnh dậy trong một gánh xiếc kỹ thuật số kỳ ảo mà không nhớ gì về bản thân hay cách mình đến đây. Xung quanh cô là những nhân vật kỳ dị đã bị mắc kẹt ở đây từ lâu, dần mất đi ký ức về thế giới thực. Kẻ cai quản xiếc — Caine, AI hình chú hề đầy bí ẩn — tuyên bố không có lối thoát. Nhưng khi những sự kiện kỳ lạ bắt đầu xảy ra và cấu trúc của thế giới số bắt đầu lung lay, Pomni nhận ra có thể tồn tại một sự thật mà Caine đã giấu kín từ đầu. Phần cuối của series hiện tượng được hàng chục triệu người theo dõi trên toàn cầu.",                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/t/h/the_amazing_digital_circus_poster_vn.jpg",
                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/t/h/the_amazing_digital_circus_poster_vn.jpg",
                "NOW_SHOWING"
            );
            movieDbHelper.insertOrUpdateMovie(
                "TẠM BIỆT GOHAN",
                "Hoạt hình, Hành động, Viễn tưởng",
                "P",
                "Suốt mười năm đằng đẵng, chú chó hoang lông trắng với chiếc mũi đỏ mang tên 'GOHAN' cứ thế phiêu dạt giữa cuộc đời, ôm trọn những ký ức chẳng thể phai nhòa. Đó là sự ấm áp bình lặng bên người chủ đầu tiên – một kỹ sư ô tô người Nhật sắp sửa nghỉ hưu. Là những ngày tháng rộn ràng bên người chủ thứ hai – cô giúp việc trẻ người Miến Điện làm việc tại trạm cứu hộ thú cưng. Và cuối cùng, là những bài học thầm lặng chú dạy cho người chủ hiện tại – một sinh viên mỹ thuật, người lần đầu tiên trong đời học cách định nghĩa thế nào là tình yêu. Một câu chuyện về thời gian, về những cuộc hội ngộ và chia ly, và về một chú chó ghi nhớ tất cả",
                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/2/_/2.2._gohan_-_main_poster_-_size_web_app.jpg",
                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/2/_/2.2._gohan_-_main_poster_-_size_web_app.jpg",
                "NOW_SHOWING"
            );

            // COMING SOON (11 movies)
            movieDbHelper.insertOrUpdateMovie(
                "CÂU CHUYỆN ĐỒ CHƠI 5",
                "Hoạt hình, Phiêu lưu",
                "20/06/2026",
                    "Woody, Buzz Lightyear và những người bạn đồ chơi thân quen trở lại trong hành trình xúc động và hồi hộp nhất từ trước đến nay. Bonnie — cô chủ nhỏ — ngày càng lớn lên và thế giới công nghệ số bắt đầu thu hút sự chú ý của cô bé nhiều hơn những món đồ chơi truyền thống. Khi một trợ lý AI thông minh xuất hiện và dần chiếm lấy vị trí trong trái tim Bonnie, Woody phải đặt câu hỏi về ý nghĩa của sự tồn tại và tình yêu thương thực sự là gì. Phần thứ năm của series hoạt hình kinh điển hứa hẹn sẽ vừa mang đến tiếng cười vừa khiến khán giả rơi nước mắt — như những người bạn cũ gặp lại nhau sau bao năm xa cách.",                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/p/o/poster_cau_chuyen_do_choi_5_.jpg",
                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/p/o/poster_cau_chuyen_do_choi_5_.jpg",
                "COMING_SOON"
            );
            movieDbHelper.insertOrUpdateMovie(
                "MINIONS & QUÁI VẬT",
                "Hoạt hình, Hài hước",
                "03/07/2026",
                    "Đội quân Minions vàng chóe huyên náo trở lại với cuộc phiêu lưu điên rồ và hài hước nhất từ trước đến nay! Lần này, tình cờ trong một phi vụ thất bại ngoạn mục, các Minions vô tình thả tự do cho Gorgo — một sinh vật khổng lồ đáng sợ từng bị giam cầm dưới lòng đất hàng trăm năm. Nhưng thay vì hung dữ như truyền thuyết, Gorgo lại tỏ ra... vô cùng ngây thơ và cô đơn. Gru phải đối mặt với bài toán nan giải: giải thích với cả thế giới về con quái vật đang ngủ ngon trong phòng khách nhà mình. Tràng cười sảng khoái đảm bảo cho mọi lứa tuổi!",                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/m/n/mn3_henryposter_470x700.jpg",
                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/m/n/mn3_henryposter_470x700.jpg",
                "COMING_SOON"
            );
            movieDbHelper.insertOrUpdateMovie(
                "CHÀNG MÈO MANG MŨ",
                "Hoạt hình, Hài hước, Phiêu lưu",
                "15/07/2026",
                    "Vào một buổi chiều mưa tầm tã khi hai anh em nhỏ đang chán ngắt ở nhà một mình, một chú mèo cao lớn đội chiếc mũ sọc đỏ trắng kỳ lạ bất ngờ xuất hiện trước cửa. Chú mèo này không chỉ biết nói chuyện mà còn mang theo cả một chiếc hành lý đầy những trò chơi và phép màu kỳ diệu. Trong vài giờ ngắn ngủi, cả căn nhà biến thành một thế giới phiêu lưu không tưởng. Nhưng khi mẹ sắp về, liệu mọi thứ có trở về đúng chỗ cũ kịp không? Bộ phim hoạt hình 3D rực rỡ sắc màu dựa trên truyện tranh kinh điển của Dr. Seuss, mang đến trải nghiệm điện ảnh sôi động cho cả gia đình.",                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/t/h/the_cat_in_the_hat-teaser_poster-061126-700x1000.jpg",
                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/t/h/the_cat_in_the_hat-teaser_poster-061126-700x1000.jpg",
                "COMING_SOON"
            );
            movieDbHelper.insertOrUpdateMovie(
                "Lầu chú hỏa",
                "Kinh dị, Bí ẩn",
                "30/07/2026",
                    "Giữa lòng Sài Gòn hoa lệ, dinh thự họ Hứa — hay còn gọi là Lầu Chú Hỏa — từ lâu đã trở thành một trong những địa danh bí ẩn nhất thành phố. Tương truyền rằng mỗi khi nửa đêm về, tiếng khóc của một người phụ nữ vọng ra từ tầng cao nhất của ngôi nhà cổ. Khi nhóm sinh viên ngành kiến trúc đến khảo sát ngôi nhà để làm luận văn, họ phát hiện ra hệ thống căn phòng ẩn bị bịt kín từ hàng chục năm trước. Bên trong chứa đựng bí mật của một bi kịch gia đình rợn người mà không ai dám nhắc đến. Bộ phim kinh dị liêu trai khai thác truyền thuyết đô thị Sài Gòn nổi tiếng nhất.",                "https://moveek.com/phim/lau-chu-hoa/",
                null,
                "COMING_SOON"
            );
            movieDbHelper.insertOrUpdateMovie(
                "Nghỉ hè sợ nghỉ hưu",
                "Hài hước, Gia đình",
                "15/08/2026",
                    "Ông Tám — một kế toán trưởng nghiêm túc sắp về hưu — quyết tâm tổ chức một kỳ nghỉ hè hoàn hảo để gắn kết cả đại gia đình trước khi 'chính thức già'. Kế hoạch chi tiết đến từng phút của ông sụp đổ ngay từ ngày đầu tiên khi con cái, con rể, con dâu, cháu nội cháu ngoại... mỗi người một ý kiến riêng. Từ resort sang chảnh đến bãi biển bình dân, từ thức dậy sớm tập yoga đến cả nhà ngủ nướng đến trưa — mọi thứ đều không theo đúng 'lịch trình của bố'. Bộ phim hài gia đình ấm áp về tình yêu thương qua những xung đột thế hệ đáng yêu.",                "https://cdn.moveek.com/storage/media/cache/tall/69f8387ca1de9923455425.jpg",
                "https://cdn.moveek.com/storage/media/cache/tall/69f8387ca1de9923455425.jpg",
                "COMING_SOON"
            );
            movieDbHelper.insertOrUpdateMovie(
                "NGƯỜI NHỆN: KHỞI ĐẦU MỚI",
                "Hành động, Siêu anh hùng, Viễn tưởng",
                "28/08/2026",
                    "Vũ trụ Người Nhện bước sang kỷ nguyên mới với sự xuất hiện của Miles Morales — một chàng trai trẻ từ Brooklyn đang vật lộn giữa trách nhiệm của một siêu anh hùng và cuộc sống bình thường của một học sinh cấp ba. Khi một hiểm họa từ đa vũ trụ đe dọa xóa sổ toàn bộ thực tại, Miles phải đối mặt với những phiên bản Người Nhện từ các chiều không gian song song — mỗi người mang một bi kịch và triết lý sống khác nhau. Bộ phim không chỉ là bom tấn hành động mãn nhãn mà còn là câu chuyện sâu sắc về việc định nghĩa bản thân khi mang trên vai sứ mệnh quá lớn.",                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/s/p/spider-man_brand_new_day_poster.jpg",
                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/s/p/spider-man_brand_new_day_poster.jpg",
                "COMING_SOON"
            );
            movieDbHelper.insertOrUpdateMovie(
                "GẶP GỠ THÔNG GIA: DÂU MỚI TRÌNH LÀNG",
                "Hài hước, Tình cảm",
                "12/09/2026",
                    "Linh — cô gái cá tính, thẳng thắn và không ngại nói lên suy nghĩ — chuẩn bị lần đầu tiên ra mắt nhà bạn trai với gia đình tài phiệt nổi tiếng khắp vùng. Bố mẹ chồng tương lai: một doanh nhân lạnh lùng và bà mẹ chồng khó tính theo đúng nghĩa đen của từ này. Linh quyết tâm gây ấn tượng nhưng chỉ sau vài tiếng đồng hồ, mọi thứ bắt đầu trật bánh theo cách hài hước không thể tưởng tượng được. Bộ phim hài tình cảm dựa trên những va chạm văn hóa và thế hệ đặc trưng người Việt, hứa hẹn mang đến những tràng cười đồng cảm cho bất kỳ ai đã từng trải qua cảnh ra mắt nhà người yêu.",                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/4/7/470x700-fil.jpg",
                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/4/7/470x700-fil.jpg",
                "COMING_SOON"
            );
            movieDbHelper.insertOrUpdateMovie(
                "BÒ SỮA BAY",
                "Hoạt hình, Hài hước",
                "05/10/2026",
                    "Bessie, Clarabelle và đàn bò sữa ở trang trại Meadowbrook vốn chỉ quen với việc gặm cỏ và cho sữa mỗi sáng. Mọi chuyện thay đổi khi một tia sét kỳ lạ đánh trúng chuồng bò vào đêm bão, và sáng hôm sau... cả đàn bò có thể bay! Niềm vui bay lượn trên trời chưa được bao lâu thì trang trại đối diện với nguy cơ bị tập đoàn thực phẩm khổng lồ thôn tính. Đàn bò phải dùng khả năng siêu phàm mới có của mình để bảo vệ ngôi nhà thân yêu. Bộ phim hoạt hình đầy tiếng cười với thông điệp ý nghĩa về tình đoàn kết và bảo vệ môi trường sống.",                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/t/e/teaser_poster_bsb_digital_2.jpg",
                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/t/e/teaser_poster_bsb_digital_2.jpg",
                "COMING_SOON"
            );
            movieDbHelper.insertOrUpdateMovie(
                "SUPERGIRL",
                "Siêu anh hùng, Hành động, Viễn tưởng",
                "18/11/2026",
                    "Kara Zor-El — em họ của Superman — đã sống ẩn mình nhiều năm ở Trái Đất, cố gắng hòa nhập vào cuộc sống con người bình thường. Nhưng khi một đội quân từ thiên hà Phantom Zone thoát ra với sức mạnh đủ để xóa sổ cả hệ mặt trời, Kara không còn sự lựa chọn nào khác ngoài việc khoác lên mình bộ giáp đỏ-xanh huyền thoại. Hành trình của cô không chỉ là chiến đấu với kẻ thù bên ngoài mà còn là cuộc đối mặt với quá khứ đau thương của hành tinh Krypton đã mất. Bộ phim siêu anh hùng DCU với nữ chính mạnh mẽ, cảm xúc và đầy tính nhân văn.",                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/m/a/main_poster_supergirl_t13_5.jpg",
                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/m/a/main_poster_supergirl_t13_5.jpg",
                "COMING_SOON"
            );
            movieDbHelper.insertOrUpdateMovie(
                "CÔ BÉ PONYO",
                "Hoạt hình, Kỳ ảo, Gia đình",
                "15/12/2026",
                    "Ponyo — cô bé cá vàng con gái của vị thần biển cả — bị mê hoặc bởi thế giới con người sau khi được cậu bé Sosuke cứu thoát khỏi lưỡi câu. Khao khát trở thành người để ở bên Sosuke, Ponyo đã dùng phép thuật biến mình thành bé gái — nhưng điều này làm mất cân bằng tự nhiên và khiến biển cả nổi giận dữ dội. Bản nâng cấp 4K rực rỡ của kiệt tác Studio Ghibli do đạo diễn huyền thoại Hayao Miyazaki thực hiện, với màu sắc được tái hiện tươi sáng và sống động hơn bao giờ hết. Một bài thơ hoạt hình về tình bạn thuần khiết và tình yêu thiên nhiên dành cho khán giả mọi lứa tuổi.",                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/p/o/poster_kctr_-_c_b_ponyo.jpg",
                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/p/o/poster_kctr_-_c_b_ponyo.jpg",
                "COMING_SOON"
            );
            movieDbHelper.insertOrUpdateMovie(
                "HÀNH TRÌNH CỦA MOANA",
                "Hoạt hình, Nhạc kịch, Phiêu lưu",
                "25/12/2026",
                    "Moana — người lãnh đạo trẻ tuổi của đảo Motunui — một lần nữa nghe tiếng gọi của đại dương. Lần này, những ngôi sao dẫn đường cô đến một hòn đảo huyền thoại bị ẩn trong sương mù từ hàng ngàn năm trước — nơi tổ tiên của người Polynesia đã bắt đầu hành trình khám phá đại dương. Cùng với vị á thần Maui và thủy thủ đoàn mới, Moana phải đối mặt với những thế lực cổ đại đang ngăn cản sự đoàn tụ của các bộ tộc Thái Bình Dương. Bộ phim nhạc kịch hoạt hình với những bản nhạc mới đầy cảm xúc, hình ảnh mãn nhãn và thông điệp về cội nguồn văn hóa Polynesia đặc sắc.",                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/p/o/poster_hanh_trinh_cua_moana_.jpg",
                "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/p/o/poster_hanh_trinh_cua_moana_.jpg",
                "COMING_SOON"
            );
        }



        // Trigger dynamic URL scraping
        cursor = db.rawQuery("SELECT " + com.ptithcm.movieproject.storage.MovieDatabaseHelper.COLUMN_TITLE + ", " + com.ptithcm.movieproject.storage.MovieDatabaseHelper.COLUMN_ORIGINAL_URL + " FROM " + com.ptithcm.movieproject.storage.MovieDatabaseHelper.TABLE_MOVIES + " WHERE " + com.ptithcm.movieproject.storage.MovieDatabaseHelper.COLUMN_RESOLVED_URL + " IS NULL OR " + com.ptithcm.movieproject.storage.MovieDatabaseHelper.COLUMN_RESOLVED_URL + " = ''", null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String title = cursor.getString(0);
                String origUrl = cursor.getString(1);
                resolveMoviePoster(title, origUrl);
            }
            cursor.close();
        }

        // Populate lists from local DB helper
        nowShowingMoviesList.clear();
        nowShowingMoviesList.addAll(movieDbHelper.getAllNowShowing());

        comingSoonMoviesList.clear();
        comingSoonMoviesList.addAll(movieDbHelper.getAllComingSoon());

        // Hardcode a few extra backup items if lists failed
        if (nowShowingMoviesList.isEmpty()) {
            nowShowingMoviesList.add(new NowShowingMovie("Phí Phông: Quỷ Mẫu Rừng Thiêng", "Kinh dị, Giật gân", "m1"));
            nowShowingMoviesList.add(new NowShowingMovie("Ma Xó", "Kinh dị, Thần thoại", "m3"));
        }

        // Hardcode backup coming soon
        if (comingSoonMoviesList.isEmpty()) {
            comingSoonMoviesList.add(new ComingSoonMovie("Câu Chuyện Đồ Chơi 5", "20/06/2026", "Hoạt hình, Phiêu lưu", ""));
        }

        // Promos list
        promotionsList.add(new Promotion("Mã giảm 30k khi thanh toán MoMo/ZaloPay", "Ưu đãi trực tuyến cho vé xem phim", "Nhận ngay voucher trị giá 30.000đ khi thực hiện giao dịch thanh toán vé xem phim trực tuyến qua ví MoMo hoặc ZaloPay.\n■ Mã coupon: MOMO30K\n■ Hạn dùng: 30/06/2026\n■ Điều kiện: Áp dụng cho phòng chiếu 2D toàn hệ thống CineBooking.","screen1"));
        promotionsList.add(new Promotion("Bảng giá bắp nước ưu đãi", "Tiết kiệm 20% khi đặt trước combo", "Tiết kiệm tới 20% khi đặt trước combo bắp nước đi kèm cùng vé xem phim:\n■ Combo Đơn (1 Bắp + 1 Nước): 65.000đ\n■ Combo Đôi (1 Bắp + 2 Nước): 85.000đ\n■ Combo Gia Đình (2 Bắp + 3 Nước): 115.000đ\nNhận bỏng bắp ấm giòn tại quầy dịch vụ!","screen2"));
        promotionsList.add(new Promotion("Thứ Hai Vui Vẻ - Đồng giá 50k", "Ưu đãi đặc biệt đầu tuần", "Khởi động tuần mới tràn đầy năng lượng cùng suất chiếu đồng giá cực shock:\n■ Vé 2D đồng giá: 50.000đ/vé.\n■ Ngày áp dụng: Cả ngày Thứ Hai hàng tuần.\n■ Lưu ý: Không áp dụng kèm các chương trình khuyến mãi khác.","screen3"));
        promotionsList.add(new Promotion("HSSV Đồng Giá 45k", "Tiết kiệm tối đa cho giới trẻ", "Đặc quyền dành riêng cho học sinh, sinh viên khi đến rạp trải nghiệm:\n■ Vé 2D Standard: 45.000đ/vé.\n■ Điều kiện: Xuất trình thẻ HSSV chính chủ còn hạn dưới 22 tuổi.\n■ Áp dụng: Toàn quốc, từ Thứ Hai đến Thứ Sáu.","screen2"));
        promotionsList.add(new Promotion("Birthday Member - Nhận quà miễn phí", "Món quà sinh nhật ý nghĩa", "Cùng CineBooking đón mừng tuổi mới rực rỡ với quà tặng ngọt ngào:\n■ Quà tặng: Miễn phí 1 Combo Đơn (1 bắp + 1 nước ngọt).\n■ Cách nhận: Xuất trình CCCD trùng ngày sinh vào tuần sinh nhật.\n■ Đối tượng: Thành viên có thẻ Vip hoặc Standard tích điểm.","screen1"));
        promotionsList.add(new Promotion("Ưu đãi thẻ tín dụng VISA/Mastercard", "Hoàn tiền ngay 10%", "Trải nghiệm thanh toán không tiền mặt tiện lợi, nhận hoàn tiền vô đối:\n■ Ưu đãi: Hoàn tiền 10% (tối đa 50.000đ) tổng hóa đơn.\n■ Quà tặng kèm: Tặng voucher bắp ngọt miễn phí cho lần đặt tiếp theo.\n■ Áp dụng: Khi liên kết và thanh toán bằng thẻ VISA/Mastercard.","screen4"));
        promotionsList.add(new Promotion("Ngày hội Độc Thân 11/11", "Mua 1 tặng 1 nước ngọt", "Độc thân không cô đơn, đã có CineBooking đồng hành cùng bạn:\n■ Ưu đãi: Mua 1 vé xem phim bất kỳ tặng ngay 1 ly Pepsi mát lạnh.\n■ Thời gian: Suất chiếu muộn sau 21h00 ngày 11/11.\n■ Phạm vi: Áp dụng trực tiếp tại quầy thanh toán.","screen1"));
        promotionsList.add(new Promotion("Mở rạp sáng sớm - Đồng giá 45k", "Suất chiếu sớm tiết kiệm", "Dành cho những mọt phim thích tận hưởng không gian rạp yên tĩnh buổi sớm:\n■ Đồng giá vé: 45.000đ/vé.\n■ Thời gian áp dụng: Các suất chiếu trước 10h00 sáng hàng ngày.\n■ Áp dụng cho: Mọi độ tuổi phòng chiếu tiêu chuẩn 2D.","screen2"));
        promotionsList.add(new Promotion("Đại tiệc cuối tháng - Thứ Tư đồng giá", "Săn vé cực rẻ", "Đại tiệc điện ảnh tưng bừng ngày cuối tháng không thể bỏ qua:\n■ Đồng giá vé: 50.000đ cho tất cả suất chiếu.\n■ Thời gian: Ngày Thứ Tư cuối cùng của mỗi tháng lịch dương.\n■ Áp dụng cho: Toàn bộ danh sách phim đang khởi chiếu tại rạp.","screen1"));
        promotionsList.add(new Promotion("Combo Gia Đình Family - Giảm 20%", "Trải nghiệm cuối tuần trọn vẹn", "Gắn kết tình cảm gia đình cùng những bộ phim hoạt hình, bom tấn xuất sắc:\n■ Chi tiết combo: Gồm 4 vé xem phim kèm 2 Combo lớn (bắp + nước).\n■ Giảm giá: Chiết khấu trực tiếp 20% trên tổng giá trị hóa đơn gốc.\n■ Thời gian: Áp dụng vào Thứ Bảy và Chủ Nhật.","screen3"));
        promotionsList.add(new Promotion("Ưu đãi cuối tuần IMAX - Giảm 50k", "Săn vé IMAX cực cháy", "Đặc quyền tận hưởng trải nghiệm điện ảnh chuẩn đỉnh cao toàn cầu:\n■ Vé IMAX: Giảm trực tiếp 50.000đ/vé.\n■ Ngày áp dụng: Áp dụng cho các suất chiếu IMAX vào Thứ Bảy, Chủ Nhật hàng tuần.\n■ Cách nhận: Nhập mã IMAX50K tại ví voucher của bạn.","screen1"));
    }

    private void resolveMoviePoster(final String title, final String originalUrl) {
        if (originalUrl == null || originalUrl.isEmpty()) return;
        
        // If it starts with cdn or is a direct image, pre-save it immediately as resolved
        if (originalUrl.endsWith(".jpg") || originalUrl.endsWith(".jpeg") || originalUrl.endsWith(".png") || originalUrl.contains("vcdn.cloud") || originalUrl.contains("/cache/")) {
            movieDbHelper.updateResolvedUrl(title, originalUrl);
            return;
        }

        // Run background thread for okhttp scraping
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    okhttp3.OkHttpClient client = new okhttp3.OkHttpClient();
                    okhttp3.Request request = new okhttp3.Request.Builder()
                            .url(originalUrl)
                            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/115.0.0.0 Safari/537.36")
                            .build();
                    try (okhttp3.Response response = client.newCall(request).execute()) {
                        if (response.isSuccessful() && response.body() != null) {
                            String html = response.body().string();
                            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                                "<meta\\s+[^>]*property=[\"']og:image[\"']\\s+[^>]*content=[\"']([^\"']+)[\"']|<meta\\s+[^>]*content=[\"']([^\"']+)[\"']\\s+[^>]*property=[\"']og:image[\"']"
                            );
                            java.util.regex.Matcher matcher = pattern.matcher(html);
                            String resolvedUrl = null;
                            if (matcher.find()) {
                                resolvedUrl = matcher.group(1);
                                if (resolvedUrl == null) {
                                    resolvedUrl = matcher.group(2);
                                }
                            }
                            
                            if (resolvedUrl != null && !resolvedUrl.isEmpty()) {
                                final String finalResolvedUrl = resolvedUrl;
                                movieDbHelper.updateResolvedUrl(title, finalResolvedUrl);
                                android.util.Log.d("MainActivity", "Successfully resolved poster for " + title + ": " + finalResolvedUrl);
                                
                                // Refresh poster locally if required
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        // Refresh memory arrays
                                        nowShowingMoviesList.clear();
                                        nowShowingMoviesList.addAll(movieDbHelper.getAllNowShowing());
                                        comingSoonMoviesList.clear();
                                        comingSoonMoviesList.addAll(movieDbHelper.getAllComingSoon());
                                        loadStaticMoviePosters();
                                    }
                                });
                            } else {
                                android.util.Log.e("MainActivity", "Could not resolve og:image for movie " + title);
                            }
                        }
                    }
                } catch (Exception e) {
                    android.util.Log.e("MainActivity", "Error parsing movie poster for " + title, e);
                }
            }
        }).start();
    }

    private void setDetailBannerPoster(String title, String defaultHexColor) {
        if (binding.layoutDetailVisualBg == null) return;
        binding.layoutDetailVisualBg.removeAllViews();
        
        ImageView posterIv = new ImageView(this);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
        posterIv.setLayoutParams(lp);
        posterIv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        
        // Add a dark overlay view on top
        View overlay = new View(this);
        overlay.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        overlay.setBackgroundColor(Color.parseColor("#44000000")); // 25% black overlay
        
        // Category tag
        TextView categoryTag = new TextView(this);
        int margin = (int)(16 * getResources().getDisplayMetrics().density);
        FrameLayout.LayoutParams tagLp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        tagLp.gravity = android.view.Gravity.BOTTOM | android.view.Gravity.START;
        tagLp.leftMargin = margin;
        tagLp.bottomMargin = margin;
        categoryTag.setLayoutParams(tagLp);
        categoryTag.setId(R.id.tv_detail_category_tag);
        categoryTag.setPadding((int)(12 * getResources().getDisplayMetrics().density), (int)(5 * getResources().getDisplayMetrics().density), (int)(12 * getResources().getDisplayMetrics().density), (int)(5 * getResources().getDisplayMetrics().density));
        categoryTag.setTextColor(Color.WHITE);
        categoryTag.setTextSize(11);
        categoryTag.setLetterSpacing(0.03f);
        categoryTag.setTypeface(null, android.graphics.Typeface.BOLD);
        categoryTag.setBackgroundColor(Color.parseColor(defaultHexColor));
        
        binding.layoutDetailVisualBg.addView(posterIv);
        binding.layoutDetailVisualBg.addView(overlay);
        binding.layoutDetailVisualBg.addView(categoryTag);
        
        String url = getPosterUrlFlexible(title);
        if (url != null && !url.isEmpty()) {
            com.bumptech.glide.Glide.with(this)
                .load(url)
                .placeholder(R.drawable.ic_ticket)
                .into(posterIv);
        } else {
            String origUrl = movieDbHelper.getOriginalUrlByTitle(title);
            if (origUrl != null && (origUrl.endsWith(".jpg") || origUrl.endsWith(".png") || origUrl.contains("vcdn.cloud") || origUrl.contains("/cache/"))) {
                com.bumptech.glide.Glide.with(this)
                    .load(origUrl)
                    .placeholder(R.drawable.ic_ticket)
                    .into(posterIv);
            } else {
                posterIv.setImageResource(R.drawable.ic_ticket);
                posterIv.setColorFilter(Color.WHITE);
                posterIv.setBackgroundColor(Color.parseColor(defaultHexColor));
                posterIv.setPadding(120, 40, 120, 40);
            }
        }
    }

    private void showPromoDialog(Promotion item) {
        if (layoutItemDetail == null || item == null) return;

        binding.tvDetailHeaderTitle.setText("CHI TIẾT ƯU ĐÃI & KHUYẾN MÃI");
        binding.tvDetailCategoryTag.setText("ƯU ĐÃI HOT");
        binding.tvDetailCategoryTag.setBackgroundColor(Color.parseColor("#F59E0B"));
        binding.tvDetailTitle.setText(item.title);

        binding.tvDetailLabelRow1.setText("ĐIỀU KIỆN ÁP DỤNG:");
        binding.tvDetailValueRow1.setText("Tất cả phòng chiếu CineBooking");
        binding.tvDetailLabelRow2.setText("ĐIỀU KIỆN SỬ DỤNG:");
        binding.tvDetailValueRow2.setText("Dành cho tất cả khách hàng / thành viên hệ thống");

        binding.tvDetailSynopsis.setText(item.details);

        if (currentUser == null) {
            binding.btnDetailAction.setVisibility(View.GONE);
        } else {
            binding.btnDetailAction.setVisibility(View.VISIBLE);
            binding.btnDetailAction.setText("LƯU ƯU ĐÃI NÀY VÀO VÍ");
            binding.btnDetailAction.setOnClickListener(v -> {
                savePromotionToWallet(item.title);
            });
        }

        // Hiển thị ảnh banner động dựa trên imageResName
        if (binding.layoutDetailVisualBg != null) {
            binding.layoutDetailVisualBg.removeAllViews();
            ImageView promoIv = new ImageView(this);
            promoIv.setLayoutParams(new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            promoIv.setScaleType(ImageView.ScaleType.CENTER_CROP);

            int resId = getResources().getIdentifier(item.imageResName, "drawable", getPackageName());
            if (resId != 0) {
                promoIv.setImageResource(resId);
            } else {
                promoIv.setBackgroundColor(Color.parseColor("#7C2D12"));
            }
            binding.layoutDetailVisualBg.addView(promoIv);
        }

        switchToScreen(layoutItemDetail);
    }

    private boolean isTimeSlotPast(java.util.Calendar slotCal, String timeStr) {
        java.util.Calendar currentCal = java.util.Calendar.getInstance();
        
        String[] parts = timeStr.split(":");
        int hour = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);
        
        java.util.Calendar checkCal = (java.util.Calendar) slotCal.clone();
        checkCal.set(java.util.Calendar.HOUR_OF_DAY, hour);
        checkCal.set(java.util.Calendar.MINUTE, minute);
        checkCal.set(java.util.Calendar.SECOND, 0);
        checkCal.set(java.util.Calendar.MILLISECOND, 0);
        
        return checkCal.before(currentCal);
    }

    private void renderDates(final String[] dateLabels, final String[] dateValueStrings, final int[] selectedDateIndex, final String[] selectedTimeStr, final Runnable renderTimes, final java.util.Calendar[] calendars) {
        binding.layoutShowtimeDatesContainer.removeAllViews();
        for (int i = 0; i < 5; i++) {
            final int index = i;
            MaterialCardView dateCard = new MaterialCardView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                (int) (112 * getResources().getDisplayMetrics().density),
                (int) (72 * getResources().getDisplayMetrics().density)
            );
            lp.setMargins(0, 0, (int) (12 * getResources().getDisplayMetrics().density), 0);
            dateCard.setLayoutParams(lp);
            dateCard.setRadius((float) (14 * getResources().getDisplayMetrics().density));
            dateCard.setStrokeWidth(0);
            dateCard.setCardElevation(0);
            
            if (selectedDateIndex[0] == index) {
                dateCard.setCardBackgroundColor(Color.parseColor("#E11D48"));
            } else {
                dateCard.setCardBackgroundColor(Color.parseColor("#1B1D2C"));
            }
            
            LinearLayout inner = new LinearLayout(this);
            inner.setOrientation(LinearLayout.VERTICAL);
            inner.setGravity(android.view.Gravity.CENTER);
            inner.setPadding(8, 8, 8, 8);
            
            TextView tv = new TextView(this);
            tv.setText(dateLabels[i]);
            tv.setGravity(android.view.Gravity.CENTER);
            tv.setTextSize(13);
            tv.setTypeface(null, android.graphics.Typeface.BOLD);
            tv.setTextColor(Color.WHITE);
            
            inner.addView(tv);
            dateCard.addView(inner);
            
            dateCard.setOnClickListener(v -> {
                selectedDateIndex[0] = index;
                selectedTimeStr[0] = ""; // Reset time selection on date swap
                renderDates(dateLabels, dateValueStrings, selectedDateIndex, selectedTimeStr, renderTimes, calendars);
                renderTimes.run();
            });
            
            binding.layoutShowtimeDatesContainer.addView(dateCard);
        }
    }

    private void showShowtimeSelectionDialog(final String movieTitle) {
        if (layoutShowtimeSelection == null) return;

        switchToScreen(layoutShowtimeSelection);
        binding.tvShowtimeMovieTitle.setText(movieTitle.toUpperCase());

        // Đổ ảnh poster của phim lên vùng Banner Top
        if (binding.imgShowtimeMoviePoster != null) {
            String posterUrl = getPosterUrlFlexible(movieTitle);
            if (posterUrl != null && !posterUrl.isEmpty()) {
                com.bumptech.glide.Glide.with(this)
                        .load(posterUrl)
                        .placeholder(R.drawable.ic_ticket)
                        .error(R.drawable.ic_ticket)
                        .into(binding.imgShowtimeMoviePoster);
            } else {
                binding.imgShowtimeMoviePoster.setImageResource(R.drawable.ic_ticket);
            }
        }

        // =========================================================================
        // CODE THÊM MỚI: Truy vấn lấy mô tả chi tiết từ cơ sở dữ liệu SQLite
        // =========================================================================
        String movieDescription = "";
        try {
            android.database.sqlite.SQLiteDatabase db = movieDbHelper.getReadableDatabase();
            // Thực hiện tìm kiếm thông tin dòng dữ liệu có tên phim tương ứng trùng khớp
            android.database.Cursor cursor = db.rawQuery(
                    "SELECT * FROM " + com.ptithcm.movieproject.storage.MovieDatabaseHelper.TABLE_MOVIES +
                            " WHERE LOWER(" + com.ptithcm.movieproject.storage.MovieDatabaseHelper.COLUMN_TITLE + ") = ?",
                    new String[]{movieTitle.toLowerCase().trim()}
            );
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    // Tự động dò tìm số chỉ mục vị trí cột mô tả một cách an toàn nhất
                    int descIdx = cursor.getColumnIndex("description");
                    if (descIdx == -1) descIdx = cursor.getColumnIndex("synopsis");
                    if (descIdx == -1) descIdx = cursor.getColumnIndex("movie_description");

                    if (descIdx != -1) {
                        movieDescription = cursor.getString(descIdx);
                    }
                }
                cursor.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Tiến hành đổ chuỗi mô tả lấy được vào View giao diện
        if (binding.tvShowtimeMovieDescription != null) {
            if (movieDescription != null && !movieDescription.isEmpty()) {
                binding.tvShowtimeMovieDescription.setText(movieDescription);
                binding.tvShowtimeMovieDescription.setVisibility(View.VISIBLE);
                if (binding.viewShowtimeDescDivider != null) {
                    binding.viewShowtimeDescDivider.setVisibility(View.VISIBLE);
                }
            } else {
                // Ẩn vùng hiển thị đi nếu bộ phim này không có nội dung mô tả
                binding.tvShowtimeMovieDescription.setVisibility(View.GONE);
                if (binding.viewShowtimeDescDivider != null) {
                    binding.viewShowtimeDescDivider.setVisibility(View.GONE);
                }
            }
        }
        // =========================================================================
        // KẾT THÚC KHỐI CODE TRUY VẤN MÔ TẢ PHIM
        // =========================================================================

        // Giữ nguyên toàn bộ phần code khởi tạo Calendar và xử lý khung giờ ở phía dưới...
        final java.util.Calendar calendar = java.util.Calendar.getInstance();
        final String[] dateLabels = new String[5];
        final String[] dateValueStrings = new String[5];
        final java.util.Calendar[] calendars = new java.util.Calendar[5];

        java.text.SimpleDateFormat dayLabelFormat = new java.text.SimpleDateFormat("dd/MM", new java.util.Locale("vi"));
        java.text.SimpleDateFormat dayOfWeekFormat = new java.text.SimpleDateFormat("EEEE", new java.util.Locale("vi"));
        
        for (int i = 0; i < 5; i++) {
            calendars[i] = (java.util.Calendar) calendar.clone();
            calendars[i].add(java.util.Calendar.DAY_OF_YEAR, i);
            
            String dayName;
            if (i == 0) {
                dayName = "Hôm nay";
            } else if (i == 1) {
                dayName = "Ngày mai";
            } else {
                dayName = dayOfWeekFormat.format(calendars[i].getTime());
                if (dayName.length() > 0) {
                    dayName = Character.toUpperCase(dayName.charAt(0)) + dayName.substring(1);
                }
            }
            dateLabels[i] = dayName + "\n" + dayLabelFormat.format(calendars[i].getTime());
            
            java.text.SimpleDateFormat fullDateFormat = new java.text.SimpleDateFormat("dd/MM/yyyy", new java.util.Locale("vi"));
            dateValueStrings[i] = dayName + " (" + fullDateFormat.format(calendars[i].getTime()) + ")";
        }

        final int[] selectedDateIndex = { -1 };
        final String[] selectedTimeStr = { "" };

        final Runnable renderTimes = new Runnable() {
            @Override
            public void run() {
                binding.layoutShowtimeClocksContainer.removeAllViews();
                
                if (selectedDateIndex[0] == -1) {
                    TextView prompt = new TextView(MainActivity.this);
                    prompt.setText("Cần chọn ngày xem phim trước để xem lịch chiếu tương ứng.");
                    prompt.setTextColor(Color.parseColor("#718096"));
                    prompt.setPadding(0, 24, 0, 24);
                    prompt.setGravity(android.view.Gravity.CENTER);
                    prompt.setTextSize(14);
                    binding.layoutShowtimeClocksContainer.addView(prompt);
                    
                    binding.btnShowtimeProceed.setEnabled(false);
                    binding.btnShowtimeProceed.setAlpha(0.5f);
                    return;
                }
                
                java.util.Calendar selectedCal = calendars[selectedDateIndex[0]];
                final String[] times = { "08:30", "10:15", "13:00", "15:45", "18:30", "21:00", "23:30" };
                
                int columns = 3;
                int numRows = (int) Math.ceil((double) times.length / columns);
                
                for (int row = 0; row < numRows; row++) {
                    LinearLayout rowLayout = new LinearLayout(MainActivity.this);
                    rowLayout.setOrientation(LinearLayout.HORIZONTAL);
                    LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    );
                    rowLp.setMargins(0, 0, 0, (int) (12 * getResources().getDisplayMetrics().density));
                    rowLayout.setLayoutParams(rowLp);
                    
                    for (int col = 0; col < columns; col++) {
                        int timesIndex = row * columns + col;
                        
                        if (timesIndex >= times.length) {
                            View spacer = new View(MainActivity.this);
                            LinearLayout.LayoutParams spacerLp = new LinearLayout.LayoutParams(0, 1);
                            spacerLp.weight = 1.0f;
                            spacerLp.setMargins(0, 0, (int) (10 * getResources().getDisplayMetrics().density), 0);
                            spacer.setLayoutParams(spacerLp);
                            rowLayout.addView(spacer);
                            continue;
                        }
                        
                        final String timeStr = times[timesIndex];
                        boolean isPast = isTimeSlotPast(selectedCal, timeStr);
                        
                        MaterialCardView timeCard = new MaterialCardView(MainActivity.this);
                        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(0, (int) (48 * getResources().getDisplayMetrics().density), 1.0f);
                        cardLp.setMargins(0, 0, (int) (10 * getResources().getDisplayMetrics().density), 0);
                        timeCard.setLayoutParams(cardLp);
                        timeCard.setRadius((float) (10 * getResources().getDisplayMetrics().density));
                        timeCard.setStrokeWidth(0);
                        timeCard.setCardElevation(0);
                        
                        if (isPast) {
                            timeCard.setAlpha(0.35f);
                            timeCard.setCardBackgroundColor(Color.parseColor("#1B1D2C"));
                        } else {
                            timeCard.setAlpha(1.0f);
                            if (selectedTimeStr[0].equals(timeStr)) {
                                timeCard.setCardBackgroundColor(Color.parseColor("#E11D48"));
                            } else {
                                timeCard.setCardBackgroundColor(Color.parseColor("#1B1D2C"));
                            }
                        }
                        
                        FrameLayout textFrame = new FrameLayout(MainActivity.this);
                        TextView tv = new TextView(MainActivity.this);
                        tv.setText(timeStr);
                        tv.setTextColor(Color.WHITE);
                        tv.setTextSize(14);
                        tv.setTypeface(null, android.graphics.Typeface.BOLD);
                        FrameLayout.LayoutParams textLp = new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.WRAP_CONTENT,
                            FrameLayout.LayoutParams.WRAP_CONTENT
                        );
                        textLp.gravity = android.view.Gravity.CENTER;
                        tv.setLayoutParams(textLp);
                        textFrame.addView(tv);
                        timeCard.addView(textFrame);
                        
                        if (isPast) {
                            timeCard.setOnClickListener(null); // Click does nothing for past slots
                        } else {
                            timeCard.setOnClickListener(v -> {
                                selectedTimeStr[0] = timeStr;
                                run();
                            });
                        }
                        
                        rowLayout.addView(timeCard);
                    }
                    binding.layoutShowtimeClocksContainer.addView(rowLayout);
                }
                
                if (!selectedTimeStr[0].equals("")) {
                    binding.btnShowtimeProceed.setEnabled(true);
                    binding.btnShowtimeProceed.setAlpha(1.0f);
                } else {
                    binding.btnShowtimeProceed.setEnabled(false);
                    binding.btnShowtimeProceed.setAlpha(0.5f);
                }
            }
        };

        // Reset state
        selectedDateIndex[0] = -1;
        selectedTimeStr[0] = "";

        // Reset state & Render initial
        renderDates(dateLabels, dateValueStrings, selectedDateIndex, selectedTimeStr, renderTimes, calendars);
        renderTimes.run();

        // Bind Confirm Action
        binding.btnShowtimeProceed.setOnClickListener(v -> {
            if (selectedDateIndex[0] != -1 && !selectedTimeStr[0].equals("")) {
                String chosenShowtime = dateValueStrings[selectedDateIndex[0]] + " - " + selectedTimeStr[0];
                initiateBooking(movieTitle, chosenShowtime);
            }
        });
    }

    private void showVouchersDialog() {
        if (currentUser != null) {
            updateUserMembershipRank(currentUser);
        }
        String currentRankStr = (currentUser == null) ? (isEnglishActive ? "Guest" : "Khách") : currentUser.rank;
        String currentPointsStr = (currentUser == null) ? "0" : String.valueOf(currentUser.points);

        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(isEnglishActive ? "OFFERS & PROMOTIONS" : "ƯU ĐÃI & KHUYẾN MÃI")
            .setMessage(isEnglishActive ? 
                ("■ Vip Member Card: " + currentRankStr + "\n■ Current loyalty points: " + currentPointsStr + " CP\n\nYour saved voucher code list:\n1. MOMO30K - Flat 30,000 VND discount on online bookings.\n2. CINEPASS10 - 10% discount on 2D tickets.") : 
                ("■ Thẻ Vip Member: " + currentRankStr + "\n■ Điểm tích lũy hiện tại: " + currentPointsStr + " CP\n\nDanh sách mã ưu đãi của bạn:\n1. MOMO30K - Giảm giá 30.000đ khi thanh toán vé trực tuyến.\n2. CINEPASS10 - Giảm 10% tổng hóa đơn cho phòng chiếu 2D."))
            .setPositiveButton(isEnglishActive ? "Close" : "Đóng", null)
            .show();
    }

    private void showSettingsDialog() {
        String[] langs = {"Tiếng Việt (Vietnamese)", "English"};
        int defaultSelected = isEnglishActive ? 1 : 0;
        
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(isEnglishActive ? "APP SETTINGS" : "CÀI ĐẶT ỨNG DỤNG")
            .setSingleChoiceItems(langs, defaultSelected, (dialog, which) -> {
                boolean newLangEn = (which == 1);
                getSharedPreferences("CinePass_Prefs", android.content.Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean("is_english", newLangEn)
                    .apply();
                isEnglishActive = newLangEn;
                applyLanguage();
                
                Toast.makeText(this, isEnglishActive ? "Language changed successfully!" : "Đã chuyển đổi ngôn ngữ thành công!", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            })
            .setNeutralButton(isEnglishActive ? "Close" : "Đóng", null)
            .show();
    }

    private void showSupportDialog() {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(isEnglishActive ? "HELP & SUPPORT" : "TRỢ GIÚP & HỖ TRỢ")
            .setMessage(isEnglishActive ? 
                ("For any questions, please contact:\n■ Support Hotline: 1900 1234 (08:30 - Midnight)\n■ Email: support@cinebooking.com\n\nFAQ Frequently Asked Questions:\n1. Can I get a ticket refund if I can't attend? -> Paid tickets are non-refundable, rescheduling is allowed up to 30 minutes before showtime.\n2. How to scan ticket at cinema? -> Go to 'My Tickets' section to show your QR ticket code.") : 
                ("Mọi thắc mắc vui lòng liên hệ:\n■ Đường dây nóng hỗ trợ: 1900 1234 (08:30 - 24:00)\n■ Địa chỉ Email: support@cinebooking.com\n\nCâu hỏi thường gặp FAQ:\n1. Tôi có được hoàn tiền vé nếu không thể tới rạp? -> Vé đã thanh toán không thể trả lại, chỉ có thể hoãn chiếu tối đa 30 phút trước thời điểm chiếu.\n2. Làm sao quét mã ở phòng vé? -> Bạn vào phần 'Vé Của Tôi' để xuất trình mã vạch/QR tương ứng."))
            .setPositiveButton(isEnglishActive ? "Close" : "Đóng", null)
            .show();
    }

    private static class SearchableMovie {
        String title;
        String genre;
        SearchableMovie(String t, String g) {
            this.title = t;
            this.genre = g;
        }
    }

    private void performLiveSearch(String query) {
        if (layoutSearchResults == null || layoutSearchResultsList == null) return;
        
        if (query.isEmpty()) {
            layoutSearchResults.setVisibility(View.GONE);
            return;
        }

        layoutSearchResultsList.removeAllViews();
        layoutSearchResults.setVisibility(View.VISIBLE);

        List<SearchableMovie> list = new ArrayList<>();
        if (movieDbHelper != null) {
            java.util.List<NowShowingMovie> showing = movieDbHelper.getAllNowShowing();
            for (NowShowingMovie m : showing) {
                list.add(new SearchableMovie(m.title, m.genre));
            }
            java.util.List<ComingSoonMovie> coming = movieDbHelper.getAllComingSoon();
            for (ComingSoonMovie m : coming) {
                list.add(new SearchableMovie(m.title, m.genre));
            }
        } else {
            list.add(new SearchableMovie("Ma Xó", "Kinh dị, Thần thoại"));
            list.add(new SearchableMovie("Phí Phông: Quỷ Mẫu Rừng Thiêng", "Kinh dị, Giật gân"));
        }

        boolean foundAny = false;
        String lowerQuery = query.toLowerCase();

        for (final SearchableMovie movie : list) {
            if (movie.title.toLowerCase().contains(lowerQuery) || movie.genre.toLowerCase().contains(lowerQuery)) {
                foundAny = true;
                
                // Create item row
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                row.setPadding(8, 12, 8, 12);
                
                LinearLayout textCol = new LinearLayout(this);
                textCol.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
                textCol.setLayoutParams(textLp);
                
                TextView titleTv = new TextView(this);
                titleTv.setText(movie.title);
                titleTv.setTextColor(Color.WHITE);
                titleTv.setTextSize(14);
                titleTv.setTypeface(null, android.graphics.Typeface.BOLD);
                textCol.addView(titleTv);
                
                TextView genreTv = new TextView(this);
                genreTv.setText(movie.genre);
                genreTv.setTextColor(Color.parseColor("#A0AEC0"));
                genreTv.setTextSize(12);
                genreTv.setPadding(0, 4, 0, 0);
                textCol.addView(genreTv);
                
                row.addView(textCol);
                
                Button bookBtn = new Button(this);
                LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, (int) (36 * getResources().getDisplayMetrics().density));
                bookBtn.setLayoutParams(btnLp);
                bookBtn.setText("ĐẶT VÉ");
                bookBtn.setTransformationMethod(null);
                bookBtn.setTextSize(11);
                bookBtn.setTextColor(Color.WHITE);
                bookBtn.setBackgroundColor(Color.parseColor("#E11D48"));
                bookBtn.setPadding(16, 0, 16, 0);
                
                boolean isComingSoon = false;
                String releaseDate = "";
                String synopsis = "";
                if (comingSoonMoviesList != null) {
                    for (ComingSoonMovie cs : comingSoonMoviesList) {
                        if (cs.title.equalsIgnoreCase(movie.title)) {
                            isComingSoon = true;
                            releaseDate = cs.releaseDate;
                            synopsis = cs.synopsis;
                            break;
                        }
                    }
                }
                
                final boolean fComingSoon = isComingSoon;
                final String fReleaseDate = releaseDate;
                final String fSynopsis = synopsis;

                if (fComingSoon) {
                    bookBtn.setText("SẮP CHIẾU");
                    bookBtn.setBackgroundColor(Color.parseColor("#4A5568"));
                    bookBtn.setOnClickListener(v -> {
                        showComingSoonDialog(movie.title, fReleaseDate != null ? fReleaseDate : "Sắp khởi chiếu", fSynopsis != null ? fSynopsis : "");
                    });
                } else {
                    bookBtn.setOnClickListener(v -> {
                        etHomeSearch.setText("");
                        layoutSearchResults.setVisibility(View.GONE);
                        showShowtimeSelectionDialog(movie.title);
                    });
                }
                
                row.addView(bookBtn);
                layoutSearchResultsList.addView(row);
                
                // Add separator
                View sep = new View(this);
                sep.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1));
                sep.setBackgroundColor(Color.parseColor("#2E303A"));
                layoutSearchResultsList.addView(sep);
            }
        }

        if (!foundAny) {
            TextView noResult = new TextView(this);
            noResult.setText("Không tìm thấy kết quả nào.");
            noResult.setTextColor(Color.parseColor("#718096"));
            noResult.setPadding(8, 16, 8, 16);
            noResult.setGravity(android.view.Gravity.CENTER);
            layoutSearchResultsList.addView(noResult);
        }
    }

    private void renderCinemas() {
        if (cinemasList.isEmpty()) {
            cinemasList.add(new Cinema(
                "CinePass Landmark 81",
                "Tầng B1, TTTM Vincom Landmark 81, 772 Điện Biên Phủ, Phường 22, Bình Thạnh, TP. Hồ Chí Minh",
                "08:30 - Midnight",
                "1900 1234",
                "#1E3A8A" // Deep Blue Indigo
            ));
            cinemasList.add(new Cinema(
                "CinePass Vincom Đồng Khởi",
                "Tầng 3, TTTM Vincom Center Đồng Khởi, 72 Lê Thánh Tôn, Bến Nghé, Quận 1, TP. Hồ Chí Minh",
                "09:00 - 23:30",
                "1900 5678",
                "#7C2D12" // Sunset Rust Orange-Red
            ));
            cinemasList.add(new Cinema(
                "CinePass Mipec Tây Sơn",
                "Tầng 5, TTTM Mipec Tower, 229 Tây Sơn, Ngã Tư Sở, Đống Đa, Hà Nội",
                "08:00 - 23:00",
                "1900 9999",
                "#065F46" // Forest Emerald Green
            ));
        }

        binding.layoutCinemasListContainer.removeAllViews();
        float density = getResources().getDisplayMetrics().density;

        for (final Cinema cinema : cinemasList) {
            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cardLp.setMargins(0, 0, 0, (int) (16 * density));
            card.setLayoutParams(cardLp);
            card.setRadius(12 * density);
            card.setStrokeWidth(0);
            card.setCardElevation(0);
            card.setCardBackgroundColor(Color.parseColor("#131520"));

            LinearLayout cardInner = new LinearLayout(this);
            cardInner.setOrientation(LinearLayout.VERTICAL);
            cardInner.setPadding((int) (18 * density), (int) (18 * density), (int) (18 * density), (int) (18 * density));

            TextView mName = new TextView(this);
            mName.setText(cinema.name);
            mName.setTextColor(Color.parseColor("#E11D48"));
            mName.setTypeface(null, android.graphics.Typeface.BOLD);
            mName.setTextSize(16);
            cardInner.addView(mName);

            TextView mAddress = new TextView(this);
            mAddress.setText(cinema.address);
            mAddress.setTextColor(Color.parseColor("#CBD5E0"));
            mAddress.setTextSize(13);
            mAddress.setPadding(0, (int) (6 * density), 0, 0);
            cardInner.addView(mAddress);

            TextView mHours = new TextView(this);
            mHours.setText("Giờ mở cửa: " + cinema.hours);
            mHours.setTextColor(Color.parseColor("#A0AEC0"));
            mHours.setTextSize(12);
            mHours.setPadding(0, (int) (14 * density), 0, 0);
            cardInner.addView(mHours);

            TextView mPhone = new TextView(this);
            mPhone.setText("Đường dây nóng: " + cinema.phone);
            mPhone.setTextColor(Color.parseColor("#A0AEC0"));
            mPhone.setTextSize(12);
            mPhone.setPadding(0, (int) (2 * density), 0, 0);
            cardInner.addView(mPhone);

            TextView mAction = new TextView(this);
            mAction.setText("■ BẤM XEM CHI TIẾT & HÌNH ẢNH");
            mAction.setTextColor(Color.parseColor("#E11D48"));
            mAction.setTextSize(11);
            mAction.setTypeface(null, android.graphics.Typeface.BOLD);
            mAction.setPadding(0, (int) (14 * density), 0, 0);
            cardInner.addView(mAction);

            card.addView(cardInner);

            card.setOnClickListener(v -> showCinemaDetails(cinema));

            binding.layoutCinemasListContainer.addView(card);
        }
    }

    private void showCinemaDetails(Cinema cinema) {
        if (layoutCinemaDetail == null) return;

        switchToScreen(layoutCinemaDetail);

        binding.tvCinemaDetailName.setText(cinema.name);
        binding.tvCinemaDetailAddress.setText(cinema.address);
        binding.tvCinemaDetailHours.setText(cinema.hours);
        binding.tvCinemaDetailPhone.setText(cinema.phone);

        // Customize layout backup graphic visual
        binding.layoutCinemaVisualBg.setBackgroundColor(Color.parseColor(cinema.accentColor));

        if (cinema.name.contains("Landmark")) {
            binding.tvCinemaDetailTagline.setText("TRẢI NGHIỆM ĐỈNH CAO CHẠM MÂY METROPOLIS");
            if (binding.imgCinemaDetailPhoto != null) {
                binding.imgCinemaDetailPhoto.setImageResource(R.drawable.ic_cinema_landmark);
            }
        } else if (cinema.name.contains("Đồng Khởi")) {
            binding.tvCinemaDetailTagline.setText("KHÔNG GIAN NGHỆ THUẬT GIỮA LÒNG SÀI GÒN");
            if (binding.imgCinemaDetailPhoto != null) {
                binding.imgCinemaDetailPhoto.setImageResource(R.drawable.ic_cinema_dong_khoi);
            }
        } else {
            binding.tvCinemaDetailTagline.setText("TINH HOA ĐIỆN ẢNH THỦ ĐÔ KÍCH THƯỚC LỚN");
            if (binding.imgCinemaDetailPhoto != null) {
                binding.imgCinemaDetailPhoto.setImageResource(R.drawable.ic_cinema_mipec);
            }
        }
    }

    private void saveBookedTicketsToPrefs() {
        try {
            if (movieDbHelper != null) {
                for (Ticket t : bookedTickets) {
                    if (t.isPaid) {
                        movieDbHelper.insertOrUpdateTicket(t);
                    }
                }
            }
            android.content.SharedPreferences prefs = getSharedPreferences("CinePass_Prefs", android.content.Context.MODE_PRIVATE);
            android.content.SharedPreferences.Editor editor = prefs.edit();
            com.google.gson.Gson gson = new com.google.gson.Gson();
            
            // Only serialize paid tickets
            List<Ticket> paidTicketsOnly = new ArrayList<>();
            for (Ticket t : bookedTickets) {
                if (t.isPaid) {
                    paidTicketsOnly.add(t);
                }
            }
            String json = gson.toJson(paidTicketsOnly);
            editor.putString("booked_tickets", json);
            editor.apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private final android.os.Handler ticketPruneHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable ticketPruneRunnable = new Runnable() {
        @Override
        public void run() {
            checkAndPruneExpiredTickets();
            ticketPruneHandler.postDelayed(this, 1000);
        }
    };

    private void startTicketsPruning() {
        ticketPruneHandler.post(ticketPruneRunnable);
    }

    private void stopTicketsPruning() {
        ticketPruneHandler.removeCallbacks(ticketPruneRunnable);
    }

    private void checkAndPruneExpiredTickets() {
        boolean changed = false;
        long now = System.currentTimeMillis();
        java.util.Iterator<Ticket> iterator = bookedTickets.iterator();
        while (iterator.hasNext()) {
            Ticket t = iterator.next();
            if (!t.isPaid) {
                long elapsed = now - t.bookingTimestamp;
                if (elapsed >= 10 * 60 * 1000) { // 10 minutes limit
                    iterator.remove();
                    changed = true;
                    if (movieDbHelper != null) {
                        movieDbHelper.deleteTicket(t.orderCode);
                    }
                    
                    // If this ticket is currently active in payment screen, go back to tickets list
                    if (layoutPaymentScreen != null && layoutPaymentScreen.getVisibility() == View.VISIBLE) {
                        if (binding.tvPaymentBankMemo != null) {
                            String currentMemo = binding.tvPaymentBankMemo.getText().toString();
                            String expiredPromoCodeMatch = "CP" + (t.orderCode != null ? t.orderCode.replace("CP-", "") : "");
                            if (currentMemo.equals(expiredPromoCodeMatch)) {
                                if (paymentCountDownTimer != null) {
                                    paymentCountDownTimer.cancel();
                                }
                                switchToScreen(layoutAppContent);
                                switchToTab(viewTabTickets);
                                Toast.makeText(MainActivity.this, isEnglishActive ? "Ticket payment hold has expired!" : "Thời gian giữ vé đã hết hạn!", Toast.LENGTH_LONG).show();
                            }
                        }
                    }
                }
            }
        }
        
        if (changed) {
            saveBookedTicketsToPrefs();
            refreshTicketsPresentation();
        } else {
            // If we have unpaid tickets and the tickets list tab is currently visible, refresh to tick down live
            boolean hasUnpaid = false;
            for (Ticket t : bookedTickets) {
                if (!t.isPaid) {
                    hasUnpaid = true;
                    break;
                }
            }
            if (hasUnpaid && viewTabTickets != null && viewTabTickets.getVisibility() == View.VISIBLE) {
                refreshTicketsPresentation();
            }
        }
    }

    private void loadBookedTicketsFromPrefs() {
        try {
            bookedTickets.clear();
            if (movieDbHelper != null) {
                List<Ticket> dbTickets = movieDbHelper.getAllTickets();
                if (dbTickets != null && !dbTickets.isEmpty()) {
                    bookedTickets.addAll(dbTickets);
                }
            }
            if (bookedTickets.isEmpty()) {
                android.content.SharedPreferences prefs = getSharedPreferences("CinePass_Prefs", android.content.Context.MODE_PRIVATE);
                String json = prefs.getString("booked_tickets", null);
                if (json != null) {
                    com.google.gson.Gson gson = new com.google.gson.Gson();
                    java.lang.reflect.Type type = new com.google.gson.reflect.TypeToken<ArrayList<Ticket>>(){}.getType();
                    ArrayList<Ticket> loaded = gson.fromJson(json, type);
                    if (loaded != null) {
                        bookedTickets.addAll(loaded);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void applyLanguage() {
        android.content.SharedPreferences prefs = getSharedPreferences("CinePass_Prefs", android.content.Context.MODE_PRIVATE);
        isEnglishActive = prefs.getBoolean("is_english", false);

        if (navTextHome != null) navTextHome.setText(isEnglishActive ? "Home" : "Trang chủ");
        if (navTextPlaces != null) navTextPlaces.setText(isEnglishActive ? "Cinemas" : "Rạp phim");
        if (navTextTickets != null) navTextTickets.setText(isEnglishActive ? "My Tickets" : "Vé của tôi");
        if (navTextProfile != null) navTextProfile.setText(isEnglishActive ? "Profile" : "Tài khoản");

        if (etHomeSearch != null) etHomeSearch.setHint(isEnglishActive ? "Search movies by title or genre..." : "Tìm kiếm phim theo tên hoặc thể loại...");

        if (binding.tvSectionNowShowing != null) {
            binding.tvSectionNowShowing.setText(isEnglishActive ? "Now Showing" : "Phim đang chiếu");
        }
        if (binding.tvSectionComingSoon != null) {
            binding.tvSectionComingSoon.setText(isEnglishActive ? "Coming Soon" : "Phim sắp chiếu");
        }
        if (binding.tvSectionPromotions != null) {
            binding.tvSectionPromotions.setText(isEnglishActive ? "Offers & Promotions" : "Ưu đãi/ Khuyến mãi");
        }

        if (binding.btnViewAllNowShowing != null) {
            binding.btnViewAllNowShowing.setText(isEnglishActive ? "View all →" : "Xem tất cả →");
        }
        if (binding.btnViewAllComingSoon != null) {
            binding.btnViewAllComingSoon.setText(isEnglishActive ? "View all →" : "Xem tất cả →");
        }
        if (binding.btnViewAllPromotions != null) {
            binding.btnViewAllPromotions.setText(isEnglishActive ? "View all →" : "Xem tất cả →");
        }

        if (binding.tvGoRegister != null) {
            binding.tvGoRegister.setText(isEnglishActive ? "Register now" : "Đăng ký ngay");
        }
        if (binding.tvGoLogin != null) {
            binding.tvGoLogin.setText(isEnglishActive ? "Login now" : "Đăng nhập ngay");
        }
        if (binding.btnLoginSubmit != null) {
            binding.btnLoginSubmit.setText(isEnglishActive ? "LOGIN" : "ĐĂNG NHẬP");
        }
        if (binding.btnRegSubmit != null) {
            binding.btnRegSubmit.setText(isEnglishActive ? "REGISTER" : "ĐĂNG KÝ");
        }
        if (binding.cbRegTerms != null) {
            binding.cbRegTerms.setText(isEnglishActive ? "I agree to the Terms and Conditions of CinePass" : "Tôi đồng ý với các Điều khoản và Chế độ sử dụng của CinePass");
        }

        // Translate profile headers and labels
        if (binding.tvProfileHeader != null) {
            binding.tvProfileHeader.setText(isEnglishActive ? "MY PROFILE" : "HỒ SƠ CỦA TÔI");
        }
        if (binding.tvCinemasHeader != null) {
            binding.tvCinemasHeader.setText(isEnglishActive ? "CINEPASS THEATRES" : "HỆ THỐNG RẠP CINEPASS");
        }
        if (binding.tvCinemaDetailHeader != null) {
            binding.tvCinemaDetailHeader.setText(isEnglishActive ? "CINEMA DETAILS" : "CHI TIẾT RẠP CHIẾU");
        }
        if (binding.tvCinemaDetailAmenitiesHeader != null) {
            binding.tvCinemaDetailAmenitiesHeader.setText(isEnglishActive ? "STANDARD CINEMA AMENITIES" : "TIỆN ÍCH TIÊU CHUẨN RẠP");
        }
        if (binding.tvCinemaDetailAmenitiesContent != null) {
            binding.tvCinemaDetailAmenitiesContent.setText(isEnglishActive ? 
                "■ Immersive multi-directional Dolby Atmos surround sound system\n■ Crisp in-picture RGB Laser digital screen projections\n■ Luxurious high-grade plush chairs with spacious legroom\n■ Dynamic concessions food counters with tasty flavored popcorn" : 
                "■ Hệ thống âm thanh vòm Dolby Atmos đa hướng trung thực\n■ Công nghệ máy chiếu kỹ thuật số Laser RGB sắc nét vượt trội\n■ Ghế ngồi cao cấp, êm ái với không gian để chân rộng rãi\n■ Khu vực quầy bỏng nước đa dạng nhiều hương vị thơm ngon");
        }
        if (binding.btnCinemaDetailAction != null) {
            binding.btnCinemaDetailAction.setText(isEnglishActive ? "BOOK TICKETS NOW" : "ĐẶT VÉ NGAY BÂY GIỜ");
        }
        if (binding.tvCpHeader != null) {
            binding.tvCpHeader.setText(isEnglishActive ? "CHANGE PASSWORD" : "THAY ĐỔI MẬT KHẨU");
        }
        if (binding.btnProfileChangePass != null) {
            binding.btnProfileChangePass.setText(isEnglishActive ? "Change Password" : "Thay Đổi Mật Khẩu");
        }
        if (binding.btnCpSubmit != null) {
            binding.btnCpSubmit.setText(isEnglishActive ? "SAVE CHANGES" : "LƯU THAY ĐỔI");
        }

        if (binding.tilCpOld != null) {
            binding.tilCpOld.setHint(isEnglishActive ? "Current password" : "Mật khẩu hiện tại");
        }
        if (binding.tilCpNew != null) {
            binding.tilCpNew.setHint(isEnglishActive ? "New password (Minimum 6 characters)" : "Mật khẩu mới (Tối thiểu 6 ký tự)");
        }
        if (binding.tilCpConfirm != null) {
            binding.tilCpConfirm.setHint(isEnglishActive ? "Confirm new password" : "Xác nhận mật khẩu mới");
        }

        if (binding.tvBookingScreenVisualizer != null) {
            binding.tvBookingScreenVisualizer.setText(isEnglishActive ? "MOVIE SCREEN" : "MÀN CHIẾU PHIM");
        }
        if (binding.tilBookingVoucher != null) {
            binding.tilBookingVoucher.setHint(isEnglishActive ? "Coupon Code (e.g. CINEPASS10)" : "Voucher giảm giá (VD: CINEPASS10)");
        }
        if (binding.btnBookingCustomBack != null) {
            binding.btnBookingCustomBack.setText(isEnglishActive ? "Back" : "Quay lại");
        }

        if (binding.tvShowtimeHeaderTitle != null) {
            binding.tvShowtimeHeaderTitle.setText(isEnglishActive ? "SELECT SHOWTIME" : "CHỌN SUẤT CHIẾU");
        }
        if (binding.tvShowtimeFormatInfo != null) {
            binding.tvShowtimeFormatInfo.setText(isEnglishActive ? "2D DIGITAL • SUBTITLES & DUBBING" : "2D DIGITAL • THUYẾT MINH / PHỤ ĐỀ");
        }
        if (binding.tvShowtimeDateHeader != null) {
            binding.tvShowtimeDateHeader.setText(isEnglishActive ? "1. CHOOSE DATE OF SHOWTIME:" : "1. CHỌN NGÀY LỊCH CHIẾU:");
        }
        if (binding.tvShowtimeClockHeader != null) {
            binding.tvShowtimeClockHeader.setText(isEnglishActive ? "2. CHOOSE TIME OF SHOWTIME:" : "2. CHỌN KHUNG GIỜ CHIẾU:");
        }
        if (binding.tvShowtimeClockHint != null) {
            binding.tvShowtimeClockHint.setText(isEnglishActive ? "* Past showtime slots of the day will be disabled." : "* Các suất chiếu đã diễn ra trong ngày sẽ bị làm mờ và không thể chọn.");
        }
        if (binding.btnShowtimeProceed != null) {
            binding.btnShowtimeProceed.setText(isEnglishActive ? "CONFIRM SELECTED SHOWTIME" : "XÁC NHẬN CHỌN SUẤT CHIẾU");
        }

        if (binding.tvPaymentHeaderTitle != null) {
            binding.tvPaymentHeaderTitle.setText(isEnglishActive ? "QR PAYMENT GATEWAY" : "CỔNG THANH TOÁN QR");
        }

        if (binding.tvLoginSubtitle != null) {
            binding.tvLoginSubtitle.setText(isEnglishActive ? "Log in to your account" : "Đăng nhập tài khoản của bạn");
        }
        if (binding.tilLoginEmail != null) {
            binding.tilLoginEmail.setHint(isEnglishActive ? "Email" : "Email");
        }
        if (binding.tilLoginPassword != null) {
            binding.tilLoginPassword.setHint(isEnglishActive ? "Password" : "Mật khẩu");
        }
        if (binding.tvLoginDontHaveAcc != null) {
            binding.tvLoginDontHaveAcc.setText(isEnglishActive ? "Don't have an account? " : "Chưa có tài khoản? ");
        }
        if (binding.btnLoginGuest != null) {
            binding.btnLoginGuest.setText(isEnglishActive ? "Continue as Guest" : "Trải nghiệm trước với tư cách Khách");
        }

        if (binding.tvRegisterSubtitle != null) {
            binding.tvRegisterSubtitle.setText(isEnglishActive ? "Register new account" : "Đăng ký tài khoản mới");
        }
        if (binding.tilRegName != null) {
            binding.tilRegName.setHint(isEnglishActive ? "Full Name" : "Họ và Tên");
        }
        if (binding.tilRegPhone != null) {
            binding.tilRegPhone.setHint(isEnglishActive ? "Phone Number" : "Số điện thoại");
        }
        if (binding.tilRegEmail != null) {
            binding.tilRegEmail.setHint(isEnglishActive ? "Email" : "Email");
        }
        if (binding.tilRegPassword != null) {
            binding.tilRegPassword.setHint(isEnglishActive ? "Password" : "Mật khẩu");
        }
        if (binding.tilRegConfirmPassword != null) {
            binding.tilRegConfirmPassword.setHint(isEnglishActive ? "Confirm password" : "Xác nhận mật khẩu");
        }
        if (binding.tvRegisterAlreadyHaveAcc != null) {
            binding.tvRegisterAlreadyHaveAcc.setText(isEnglishActive ? "Already have an account? " : "Đã có tài khoản? ");
        }

        if (binding.tvMenuProfile != null) {
            binding.tvMenuProfile.setText(isEnglishActive ? "Account & Profile" : "Tài khoản & Hồ sơ");
        }
        if (binding.tvMenuBookingHistory != null) {
            binding.tvMenuBookingHistory.setText(isEnglishActive ? "Transaction History" : "Lịch sử giao dịch");
        }
        if (binding.tvMenuVouchers != null) {
            binding.tvMenuVouchers.setText(isEnglishActive ? "Offers & Promotions" : "Ưu đãi & Khuyến mãi");
        }
        if (binding.tvMenuSettings != null) {
            binding.tvMenuSettings.setText(isEnglishActive ? "Settings" : "Cài đặt");
        }
        if (binding.tvMenuSupport != null) {
            binding.tvMenuSupport.setText(isEnglishActive ? "Help & Support" : "Trợ giúp & Hỗ trợ");
        }

        // Refresh dynamic UI elements
        loadUserData();
        refreshTicketsPresentation();
        recalculatePricing();
    }

    private void savePromotionToWallet(String promoTitle) {
        if (currentUser == null) return;
        String key = "saved_promos_" + currentUser.email;
        android.content.SharedPreferences prefs = getSharedPreferences("CinePass_Prefs", android.content.Context.MODE_PRIVATE);
        String savedString = prefs.getString(key, "");
        java.util.Set<String> savedSet = new java.util.LinkedHashSet<>();
        if (!savedString.isEmpty()) {
            savedSet.addAll(java.util.Arrays.asList(savedString.split(";;;")));
        }
        if (savedSet.contains(promoTitle)) {
            Toast.makeText(this, isEnglishActive ? "This offer has been saved already!" : "Ưu đãi này đã được lưu vào ví trước đó!", Toast.LENGTH_SHORT).show();
            return;
        }
        savedSet.add(promoTitle);
        StringBuilder sb = new StringBuilder();
        for (String s : savedSet) {
            if (sb.length() > 0) sb.append(";;;");
            sb.append(s);
        }
        prefs.edit().putString(key, sb.toString()).apply();
        Toast.makeText(this, isEnglishActive ? "Offer saved to your wallet successfully!" : "Ưu đãi đã được lưu vào ví thành viên của bạn thành công!", Toast.LENGTH_SHORT).show();
    }

    private List<String> getSavedPromotions() {
        List<String> list = new ArrayList<>();
        if (currentUser == null) return list;
        String key = "saved_promos_" + currentUser.email;
        android.content.SharedPreferences prefs = getSharedPreferences("CinePass_Prefs", android.content.Context.MODE_PRIVATE);
        String savedString = prefs.getString(key, "");
        if (!savedString.isEmpty()) {
            list.addAll(java.util.Arrays.asList(savedString.split(";;;")));
        }
        return list;
    }

    private void showSavedPromotionsPage() {
        final android.app.Dialog dialog = new android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.setCancelable(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0F111E"));
        root.setPadding(30, 60, 30, 30);

        // Header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(android.view.Gravity.CENTER_VERTICAL);
        header.setPadding(0, 0, 0, 30);

        TextView backBtn = new TextView(this);
        backBtn.setText("←");
        backBtn.setTextColor(Color.WHITE);
        backBtn.setTextSize(24);
        backBtn.setTypeface(null, android.graphics.Typeface.BOLD);
        backBtn.setPadding(10, 10, 30, 10);
        backBtn.setFocusable(true);
        backBtn.setClickable(true);
        backBtn.setOnClickListener(v -> dialog.dismiss());
        header.addView(backBtn);

        TextView title = new TextView(this);
        title.setText(isEnglishActive ? "OFFERS & PROMOTIONS" : "ƯU ĐÃI & KHUYẾN MÃI");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        header.addView(title);
        root.addView(header);

        if (currentUser == null) {
            // Not logged in -> Show ONLY the requested text: "bạn chưa thêm vé nào"
            TextView emptyText = new TextView(this);
            emptyText.setText("bạn chưa thêm vé nào");
            emptyText.setTextColor(Color.parseColor("#9CA3AF"));
            emptyText.setTextSize(16);
            emptyText.setGravity(android.view.Gravity.CENTER);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
            emptyText.setLayoutParams(lp);
            root.addView(emptyText);
        } else {
            // Logged in -> Show list of saved promotions
            List<String> savedTitles = getSavedPromotions();
            List<Promotion> savedPromos = new ArrayList<>();
            for (String t : savedTitles) {
                for (Promotion p : promotionsList) {
                    if (p.title.equalsIgnoreCase(t)) {
                        savedPromos.add(p);
                        break;
                    }
                }
            }

            if (savedPromos.isEmpty()) {
                TextView emptyText = new TextView(this);
                emptyText.setText(isEnglishActive ? "No saved offers yet!" : "Bạn chưa lưu ưu đãi nào!");
                emptyText.setTextColor(Color.parseColor("#9CA3AF"));
                emptyText.setTextSize(15);
                emptyText.setGravity(android.view.Gravity.CENTER);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
                emptyText.setLayoutParams(lp);
                root.addView(emptyText);
            } else {
                android.widget.ScrollView scrollView = new android.widget.ScrollView(this);
                LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
                scrollView.setLayoutParams(scrollLp);
                scrollView.setVerticalScrollBarEnabled(false);

                LinearLayout listContainer = new LinearLayout(this);
                listContainer.setOrientation(LinearLayout.VERTICAL);
                listContainer.setPadding(0, 10, 0, 10);

                // Đoạn mã cập nhật vòng lặp for (Promotion item : savedPromos) bên trong phương thức showSavedPromotionsPage()
                for (Promotion item : savedPromos) {
                    MaterialCardView card = new MaterialCardView(this);
                    LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    cardLp.setMargins(0, 0, 0, 20);
                    card.setLayoutParams(cardLp);
                    card.setCardBackgroundColor(Color.parseColor("#131520"));
                    card.setCardElevation(0);
                    card.setRadius(24.0f);
                    card.setStrokeWidth(0);

                    LinearLayout cardInner = new LinearLayout(this);
                    cardInner.setOrientation(LinearLayout.HORIZONTAL);
                    cardInner.setPadding(16, 16, 16, 16);
                    cardInner.setGravity(android.view.Gravity.CENTER_VERTICAL);

                    MaterialCardView imgCard = new MaterialCardView(this);
                    LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(
                            (int)(80 * getResources().getDisplayMetrics().density),
                            (int)(100 * getResources().getDisplayMetrics().density));
                    imgCard.setLayoutParams(imgLp);
                    imgCard.setRadius((float)(12 * getResources().getDisplayMetrics().density));
                    imgCard.setStrokeWidth(0);
                    imgCard.setCardElevation(0);

                    FrameLayout imgBg = new FrameLayout(this);
                    imgBg.setBackgroundColor(Color.parseColor("#7C2D12"));

                    ImageView imgIcon = new ImageView(this);
                    FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
                    imgIcon.setLayoutParams(iconLp);

                    // Trích xuất hiển thị ảnh động
                    int resId = getResources().getIdentifier(item.imageResName, "drawable", getPackageName());
                    if (resId != 0) {
                        imgIcon.setImageResource(resId);
                        imgIcon.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        imgIcon.setPadding(0, 0, 0, 0);
                    } else {
                        imgIcon.setImageResource(R.drawable.ic_gift);
                        imgIcon.setColorFilter(Color.WHITE);
                        imgIcon.setPadding(32, 32, 32, 32);
                    }

                    imgBg.addView(imgIcon);
                    imgCard.addView(imgBg);
                    cardInner.addView(imgCard);

                    LinearLayout infoLayout = new LinearLayout(this);
                    infoLayout.setOrientation(LinearLayout.VERTICAL);
                    LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
                    infoLp.setMargins((int)(16 * getResources().getDisplayMetrics().density), 0, 0, 0);
                    infoLayout.setLayoutParams(infoLp);

                    TextView pTitle = new TextView(this);
                    pTitle.setText(item.title);
                    pTitle.setTextColor(Color.WHITE);
                    pTitle.setTextSize(15);
                    pTitle.setTypeface(null, android.graphics.Typeface.BOLD);
                    infoLayout.addView(pTitle);

                    TextView pSummary = new TextView(this);
                    pSummary.setText(item.summary);
                    pSummary.setTextColor(Color.parseColor("#CBD5E0"));
                    pSummary.setTextSize(12);
                    pSummary.setPadding(0, 4, 0, 4);
                    infoLayout.addView(pSummary);

                    TextView pActionHint = new TextView(this);
                    pActionHint.setText(isEnglishActive ? "■ TAP TO VIEW DETAILS" : "■ BẤM ĐỂ XEM CHI TIẾT");
                    pActionHint.setTextColor(Color.parseColor("#10B981"));
                    pActionHint.setTextSize(11);
                    pActionHint.setTypeface(null, android.graphics.Typeface.BOLD);
                    pActionHint.setPadding(0, 4, 0, 0);
                    infoLayout.addView(pActionHint);

                    cardInner.addView(infoLayout);
                    card.addView(cardInner);

                    card.setOnClickListener(v -> {
                        dialog.dismiss();
                        showPromoDialog(item); // Cập nhật sang gọi hàm showPromoDialog mới
                    });

                    listContainer.addView(card);
                }
                scrollView.addView(listContainer);
                root.addView(scrollView);
            }
        }

        dialog.setContentView(root);
        dialog.show();
    }
}
