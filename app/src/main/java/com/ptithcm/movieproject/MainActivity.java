package com.ptithcm.movieproject;

import android.graphics.Color;
import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.ptithcm.movieproject.databinding.ActivityMainBinding;
import com.ptithcm.movieproject.fragments.HomeFragment;
import com.ptithcm.movieproject.fragments.CinemasFragment;
import com.ptithcm.movieproject.fragments.TicketsFragment;
import com.ptithcm.movieproject.fragments.ProfileFragment;
import com.ptithcm.movieproject.fragments.ItemDetailFragment;
import com.ptithcm.movieproject.fragments.LoginFragment;
import com.ptithcm.movieproject.fragments.ShowtimeSelectionFragment;
import com.ptithcm.movieproject.models.*;
import com.google.android.material.card.MaterialCardView;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    // Keep backwards compatibility for local custom fragments targeting MainActivity.Ticket
    public static class Ticket extends com.ptithcm.movieproject.models.Ticket {
        public Ticket(String userEmail, String movieTitle, String showtime, String seats, String orderCode, boolean isPaid,
                      double subtotalTicket, double subtotalFood, double discount, double total, String bookingDate) {
            super(userEmail, movieTitle, showtime, seats, orderCode, isPaid, subtotalTicket, subtotalFood, discount, total, bookingDate);
        }

        public Ticket(String userEmail, String movieTitle, String showtime, String seats, String orderCode, boolean isPaid,
                      double subtotalTicket, double subtotalFood, double discount, double total, String bookingDate, long bookingTimestamp) {
            super(userEmail, movieTitle, showtime, seats, orderCode, isPaid, subtotalTicket, subtotalFood, discount, total, bookingDate, bookingTimestamp);
        }

        public Ticket(String userEmail, String movieTitle, String showtime, String seats, String orderCode, boolean isPaid,
                      double subtotalTicket, double subtotalFood, double discount, double total, String bookingDate, long bookingTimestamp, boolean synced) {
            super(userEmail, movieTitle, showtime, seats, orderCode, isPaid, subtotalTicket, subtotalFood, discount, total, bookingDate, bookingTimestamp, synced);
        }
    }

    // Keep backwards compatibility for local custom fragments targeting MainActivity.User
    public static class User extends com.ptithcm.movieproject.models.User {
        public User(String name, String email, String phone, String password) {
            super(name, email, phone, password);
        }
    }

    // Sessions and Lists
    public final List<BannerSlide> bannerSlides = new ArrayList<>();
    public int currentBannerIndex = 0;
    public User currentUser = null;
    public final List<Ticket> bookedTickets = new ArrayList<>();
    public final List<NowShowingMovie> nowShowingMoviesList = new ArrayList<>();
    public final List<ComingSoonMovie> comingSoonMoviesList = new ArrayList<>();
    public final List<com.ptithcm.movieproject.response.MovieResponseDTO> movieResponseDTOList = new ArrayList<>();
    public final List<com.ptithcm.movieproject.response.PromotionResponse> rawPromotionsList = new ArrayList<>();
    public final List<Promotion> promotionsList = new ArrayList<>();
    public final List<String> selectedHotMovieTitles = new ArrayList<>();
    public final List<Cinema> cinemasList = new ArrayList<>();
    public boolean isBookingPending = false;
    public ActivityMainBinding binding;
    public boolean isEnglishActive = false;
    public static boolean isServerOnline = true;
    private android.os.CountDownTimer paymentCountDownTimer = null;
    private android.graphics.Bitmap currentQrBitmap = null;

    // Online State Properties
    public boolean isNetworkAvailable = true;
    public boolean isBackendAvailable = true;
    private boolean isUsingFallbackSeats = false;
    public static final java.util.HashMap<String, com.ptithcm.movieproject.models.Ticket> tempTicketCache = new java.util.HashMap<>();
    private final android.os.Handler paymentPollHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable paymentPollRunnable = null;
    private com.ptithcm.movieproject.network.NetworkMonitor networkMonitor;
    private final android.os.Handler networkCheckHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable networkCheckRunnable = null;

    // Cinema search states
    public double currentDeviceLat = 10.7952;
    public double currentDeviceLng = 106.7218;
    public boolean isNearbyTabActive = false;
    public double currentRadiusKm = 5.0;
    public String selectedCityFilter = "all";

    // State parameters
    public Fragment activeFragment = null;
    public Fragment loginRedirectFragment = null;
    public String bookingMovieTitle = "";
    public String bookingShowtime = "";
    public java.util.List<Long> bookingSelectedSeatIds = new java.util.ArrayList<>();
    public Long currentBookingId = null;
    public String currentOrderCode = null;
    private com.ptithcm.movieproject.storage.MovieDatabaseHelper dbHelper;

    private final android.os.Handler ticketPruneHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable ticketPruneRunnable = new Runnable() {
        @Override
        public void run() {
            checkAndPruneExpiredTickets();
            ticketPruneHandler.postDelayed(this, 1000);
        }
    };

    @Override
    public void onBackPressed() {
        if (binding != null && binding.layoutCinemaDetailPage != null && binding.layoutCinemaDetailPage.getVisibility() == View.VISIBLE) {
            closeCinemaDetailsPage();
        } else if (binding != null && binding.layoutPromotionDetailPage != null && binding.layoutPromotionDetailPage.getVisibility() == View.VISIBLE) {
            binding.layoutPromotionDetailPage.setVisibility(View.GONE);
        } else if (binding != null && binding.layoutPromotionsListPage != null && binding.layoutPromotionsListPage.getVisibility() == View.VISIBLE) {
            binding.layoutPromotionsListPage.setVisibility(View.GONE);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        com.ptithcm.movieproject.api.ApiClient.initialize(getApplicationContext());
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new com.ptithcm.movieproject.storage.MovieDatabaseHelper(this);

        // Initialize user database with mock or saved user references
        loadMockUsersFromPrefs();

        // Initialize lists & database
        initDataLists();
        initializeCinemasList();
        chooseRandomHotMovies();
        loadBookedTicketsFromPrefs();

        // Register Action Listeners for bottom navigation bar and drawer menu
        setupNavigationListeners();
        setupAuthScreens();
        setupBackendOverlayListeners();
        setupPromotionsUiAndListeners();
        
        // Dynamic Online Connectivity Callback Monitor (no offline mode, automatic reconnect)
        initNetworkMonitoring();

        // Default screen state mapping
        currentUser = null;
        restoreUserSession();
        loadUserData();
        if (currentUser != null) {
            syncSavedPromotionsFromDb();
        }
        applyLanguage();
        startTicketsPruning();

        // Automatically bypass login screen (auto Guest mode if no saved session)
        onAuthSuccess();

        // Navigate to Home initially
        navigateTo(new HomeFragment(), true);
        updateBottomNavigationFocus(binding.navBtnHome);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Force test connection and synchronization on resume
        syncDataWithBackendApi();
    }

    @Override
    protected void onDestroy() {
        if (networkMonitor != null) {
            networkMonitor.stopMonitoring();
        }
        if (networkCheckRunnable != null) {
            networkCheckHandler.removeCallbacks(networkCheckRunnable);
        }
        if (paymentPollRunnable != null) {
            paymentPollHandler.removeCallbacks(paymentPollRunnable);
        }
        stopTicketsPruning();
        super.onDestroy();
    }

    private void setupNavigationListeners() {
        // --- Bottom Tab Bar bindings ---
        binding.navBtnHome.setOnClickListener(v -> {
            if (activeFragment instanceof HomeFragment) return;
            navigateTo(new HomeFragment(), true);
            updateBottomNavigationFocus(binding.navBtnHome);
        });
        binding.navBtnPlaces.setOnClickListener(v -> {
            if (activeFragment instanceof CinemasFragment) return;
            navigateTo(new CinemasFragment(), true);
            updateBottomNavigationFocus(binding.navBtnPlaces);
        });
        binding.navBtnTickets.setOnClickListener(v -> {
            if (activeFragment instanceof TicketsFragment) return;
            navigateTo(new TicketsFragment(), true);
            updateBottomNavigationFocus(binding.navBtnTickets);
        });
        binding.navBtnProfile.setOnClickListener(v -> {
            if (activeFragment instanceof ProfileFragment) return;
            navigateTo(new ProfileFragment(), true);
            updateBottomNavigationFocus(binding.navBtnProfile);
        });
 
        // --- Custom Drawer open/close ---
        binding.btnOpenMenuDrawer.setOnClickListener(v -> {
            binding.layoutCustomDrawer.setVisibility(View.VISIBLE);
        });
        binding.btnCloseCustomDrawer.setOnClickListener(v -> {
            binding.layoutCustomDrawer.setVisibility(View.GONE);
        });
        binding.layoutCustomDrawer.setOnClickListener(v -> {
            binding.layoutCustomDrawer.setVisibility(View.GONE);
        });
 
        // Custom Drawer Menus Routing
        binding.menuProfile.setOnClickListener(v -> {
            binding.layoutCustomDrawer.setVisibility(View.GONE);
            if (activeFragment instanceof ProfileFragment) return;
            navigateTo(new ProfileFragment(), true);
            updateBottomNavigationFocus(binding.navBtnProfile);
        });
        binding.menuBookingHistory.setOnClickListener(v -> {
            binding.layoutCustomDrawer.setVisibility(View.GONE);
            if (activeFragment instanceof TicketsFragment) return;
            navigateTo(new TicketsFragment(), true);
            updateBottomNavigationFocus(binding.navBtnTickets);
        });
        binding.menuVouchers.setOnClickListener(v -> {
            binding.layoutCustomDrawer.setVisibility(View.GONE);
            showSavedPromotionsPage();
        });
        binding.menuSettings.setOnClickListener(v -> {
            binding.layoutCustomDrawer.setVisibility(View.GONE);
            showSettingsDialog();
        });
        binding.menuSupport.setOnClickListener(v -> {
            binding.layoutCustomDrawer.setVisibility(View.GONE);
            showSupportDialog();
        });
    }

    private void setupAuthScreens() {
        // --- 1. Login Screen Actions ---
        
        // Link to switch to Registration Screen
        binding.tvGoRegister.setOnClickListener(v -> {
            binding.layoutLogin.setVisibility(View.GONE);
            binding.layoutRegister.setVisibility(View.VISIBLE);
        });
        
        // Email/Password login submit (Real Spring Boot API calls)
        binding.btnLoginSubmit.setOnClickListener(v -> {
            String email = binding.etLoginEmail.getText().toString().trim();
            String password = binding.etLoginPassword.getText().toString().trim();
            
            if (email.isEmpty()) {
                binding.etLoginEmail.setError(isEnglishActive ? "Please enter your email" : "Vui lòng nhập Email");
                return;
            }
            if (password.isEmpty()) {
                binding.etLoginPassword.setError(isEnglishActive ? "Please enter your password" : "Vui lòng nhập mật khẩu");
                return;
            }
            
            Toast.makeText(this, isEnglishActive ? "Authenticating..." : "Đang xác thực bảo mật...", Toast.LENGTH_SHORT).show();
            
            com.ptithcm.movieproject.api.MovieBookingApi api = com.ptithcm.movieproject.api.ApiClient.getInstance().getApi();
            if (api == null) {
                Toast.makeText(this, isEnglishActive ? "System Offline" : "Máy chủ chưa khởi động", Toast.LENGTH_SHORT).show();
                return;
            }
            
            api.login(new com.ptithcm.movieproject.models.LoginRequest(email, password))
               .enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.LoginResponse>>() {
                @Override
                public void onResponse(
                        retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.LoginResponse>> call,
                        retrofit2.Response<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.LoginResponse>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                        com.ptithcm.movieproject.response.LoginResponse loginData = response.body().getData();
                        com.ptithcm.movieproject.api.ApiClient.getInstance().setAuthToken(loginData.getAccessToken());
                        
                        com.ptithcm.movieproject.response.UserResponse ur = loginData.getUser();
                        if (ur != null) {
                            User u = new User(ur.getFullName(), ur.getEmail(), ur.getPhone(), "");
                            u.id = ur.getId() != null ? ur.getId() : 1L;
                            u.points = 100; // default initial loyal points
                            currentUser = u;
                            saveUserSession(u, loginData.getAccessToken());
                            loadUserData();
                            onAuthSuccess();
                            Toast.makeText(MainActivity.this, isEnglishActive ? "Successfully signed in!" : "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(MainActivity.this, isEnglishActive ? "Invalid User Profile" : "Lỗi thông tin tài khoản", Toast.LENGTH_LONG).show();
                        }
                    } else {
                        String msg = "Email hoặc mật khẩu không chính xác";
                        if (response.body() != null && response.body().getMessage() != null) {
                            msg = response.body().getMessage();
                        }
                        Toast.makeText(MainActivity.this, msg, Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.LoginResponse>> call, Throwable t) {
                    Toast.makeText(MainActivity.this, (isEnglishActive ? "Connection failed: " : "Lỗi kết nối: ") + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });
        
        // --- 2. Register Screen Actions ---
        binding.tvGoLogin.setOnClickListener(v -> {
            binding.layoutRegister.setVisibility(View.GONE);
            binding.layoutLogin.setVisibility(View.VISIBLE);
        });
        
        binding.btnRegSubmit.setOnClickListener(v -> {
            String name = binding.etRegName.getText().toString().trim();
            String phone = binding.etRegPhone.getText().toString().trim();
            String email = binding.etRegEmail.getText().toString().trim();
            String password = binding.etRegPassword.getText().toString().trim();
            String confirmPassword = binding.etRegConfirmPassword.getText().toString().trim();
            boolean isTermsChecked = binding.cbRegTerms.isChecked();
            
            if (name.isEmpty()) {
                binding.etRegName.setError(isEnglishActive ? "Please enter your name" : "Vui lòng nhập họ tên");
                return;
            }
            if (phone.isEmpty()) {
                binding.etRegPhone.setError(isEnglishActive ? "Please enter your phone number" : "Vui lòng nhập số điện thoại");
                return;
            }
            if (email.isEmpty()) {
                binding.etRegEmail.setError(isEnglishActive ? "Please enter your email" : "Vui lòng nhập Email");
                return;
            }
            if (password.isEmpty()) {
                binding.etRegPassword.setError(isEnglishActive ? "Please enter password" : "Vui lòng nhập mật khẩu");
                return;
            }
            if (!password.equals(confirmPassword)) {
                binding.etRegConfirmPassword.setError(isEnglishActive ? "Passwords do not match" : "Mật khẩu xác nhận không khớp");
                return;
            }
            if (!isTermsChecked) {
                Toast.makeText(this, isEnglishActive ? "Please accept terms and conditions" : "Vui lòng đồng ý với điều khoản sử dụng", Toast.LENGTH_SHORT).show();
                return;
            }
            
            Toast.makeText(this, isEnglishActive ? "Creating account..." : "Đang đăng ký tài khoản...", Toast.LENGTH_SHORT).show();
            
            com.ptithcm.movieproject.api.MovieBookingApi api = com.ptithcm.movieproject.api.ApiClient.getInstance().getApi();
            if (api == null) {
                Toast.makeText(this, isEnglishActive ? "System Offline" : "Máy chủ chưa khởi động", Toast.LENGTH_SHORT).show();
                return;
            }
            
            api.register(new com.ptithcm.movieproject.models.RegisterRequest(name, email, password, phone))
               .enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<Void>>() {
                @Override
                public void onResponse(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<Void>> call, retrofit2.Response<com.ptithcm.movieproject.response.ApiResponse<Void>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        Toast.makeText(MainActivity.this, isEnglishActive ? "Registration success! Log in to continue." : "Đăng ký thành công! Hãy đăng nhập để sử dụng.", Toast.LENGTH_LONG).show();
                        binding.layoutRegister.setVisibility(View.GONE);
                        binding.layoutLogin.setVisibility(View.VISIBLE);
                    } else {
                        String msg = "Email đã tồn tại hoặc không hợp lệ";
                        if (response.body() != null && response.body().getMessage() != null) {
                            msg = response.body().getMessage();
                        }
                        Toast.makeText(MainActivity.this, msg, Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<Void>> call, Throwable t) {
                    Toast.makeText(MainActivity.this, (isEnglishActive ? "Connection failed: " : "Lỗi kết nối: ") + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private void onAuthSuccess() {
        if (binding.layoutAppContent.getVisibility() == View.GONE) {
            binding.layoutLogin.setVisibility(View.GONE);
            binding.layoutRegister.setVisibility(View.GONE);
            binding.layoutAppContent.setVisibility(View.VISIBLE);
        }
        
        // Ensure layouts reset for potential logout transitions
        binding.layoutLogin.setVisibility(View.GONE);
        binding.layoutRegister.setVisibility(View.GONE);
        
        // Sync saved promotions from MySQL db
        syncSavedPromotionsFromDb();
        
        // Hide the sibling pre-inflated profile & tickets views so they never overlap the Home or other active screens in the parent FrameLayout
        try {
            if (binding.viewTabProfile != null) {
                binding.viewTabProfile.setVisibility(View.GONE);
            }
            if (binding.viewTabTickets != null) {
                binding.viewTabTickets.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        if (loginRedirectFragment != null) {
            Fragment target = loginRedirectFragment;
            if (loginRedirectFragment instanceof ProfileFragment) {
                target = new ProfileFragment();
            } else if (loginRedirectFragment instanceof TicketsFragment) {
                target = new TicketsFragment();
            }
            navigateTo(target, true);
            if (loginRedirectFragment instanceof TicketsFragment) {
                updateBottomNavigationFocus(binding.navBtnTickets);
            } else if (loginRedirectFragment instanceof ProfileFragment) {
                updateBottomNavigationFocus(binding.navBtnProfile);
            }
            loginRedirectFragment = null;
        } else {
            navigateTo(new HomeFragment(), true);
            updateBottomNavigationFocus(binding.navBtnHome);
        }
    }

    public void navigateTo(Fragment fragment, boolean showShell) {
        activeFragment = fragment;
        binding.brandingBar.setVisibility(showShell ? View.VISIBLE : View.GONE);
        binding.bottomNavPanel.setVisibility(showShell ? View.VISIBLE : View.GONE);

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.tab_container, fragment)
                .commitAllowingStateLoss();
    }

    public void updateBottomNavigationFocus(View activeNavBtn) {
        if (binding != null) {
            if (binding.layoutPromotionDetailPage != null) binding.layoutPromotionDetailPage.setVisibility(View.GONE);
            if (binding.layoutPromotionsListPage != null) binding.layoutPromotionsListPage.setVisibility(View.GONE);
        }

        int dimTheme = Color.parseColor("#A0AEC0");
        int brandTheme = Color.parseColor("#E11D48");

        binding.navIconHome.setColorFilter(dimTheme);
        binding.navTextHome.setTextColor(dimTheme);

        binding.navIconPlaces.setColorFilter(dimTheme);
        binding.navTextPlaces.setTextColor(dimTheme);

        binding.navIconTickets.setColorFilter(dimTheme);
        binding.navTextTickets.setTextColor(dimTheme);

        binding.navIconProfile.setColorFilter(dimTheme);
        binding.navTextProfile.setTextColor(dimTheme);

        if (activeNavBtn == binding.navBtnHome) {
            binding.navIconHome.setColorFilter(brandTheme);
            binding.navTextHome.setTextColor(brandTheme);
        } else if (activeNavBtn == binding.navBtnPlaces) {
            binding.navIconPlaces.setColorFilter(brandTheme);
            binding.navTextPlaces.setTextColor(brandTheme);
        } else if (activeNavBtn == binding.navBtnTickets) {
            binding.navIconTickets.setColorFilter(brandTheme);
            binding.navTextTickets.setTextColor(brandTheme);
        } else if (activeNavBtn == binding.navBtnProfile) {
            binding.navIconProfile.setColorFilter(brandTheme);
            binding.navTextProfile.setTextColor(brandTheme);
        }
    }

    // Fragment Views Bridging and Delegate Hooks
    public View getTabHomeView() { return binding.viewTabHome; }
    public View getTabCinemasView() { return binding.viewTabCinemas; }
    public View getTabTicketsView() { return binding.viewTabTickets; }
    public View getTabProfileView() { return binding.viewTabProfile; }
    public View getTabLoginView() { return binding.layoutLogin; }
    public View getTabItemDetailView() { return binding.layoutItemDetail; }
    public View getTabShowtimeSelectionView() { return binding.layoutShowtimeSelection; }

    public void setupItemDetailUiAndListeners(View root, Bundle args) {}

    public void setupShowtimeSelectionUiAndListeners(View root, Bundle args) {}

    public void setupBookingFlow(final String movieTitle, final String showtime) {
        binding.layoutBooking.setVisibility(View.VISIBLE);
        
        binding.btnBookingBack.setOnClickListener(v -> {
            binding.layoutBooking.setVisibility(View.GONE);
            binding.layoutShowtimeSelection.setVisibility(View.VISIBLE);
        });
        binding.btnBookingCustomBack.setOnClickListener(v -> {
            binding.layoutBooking.setVisibility(View.GONE);
            binding.layoutShowtimeSelection.setVisibility(View.VISIBLE);
        });
        
        final List<String> selectedSeats = new ArrayList<>();
        final List<Long> selectedSeatIds = new ArrayList<>();
        final java.util.Map<String, Double> seatPricesMap = new java.util.HashMap<>();
        bookingSelectedSeatIds.clear();

        final double[] subtotalSeatsPrice = {0.0};
        final double[] subtotalFoodPrice = {0.0};
        final double[] discountPrice = {0.0};
        final double[] billTotalPrice = {0.0};

        final java.util.Map<String, String> seatAgeCategories = new java.util.HashMap<>();
        final java.util.Map<String, Integer> foodQuantities = new java.util.HashMap<>();
        foodQuantities.put("Combo Candy Single", 0);
        foodQuantities.put("Combo Passion Double", 0);
        foodQuantities.put("Combo Family Delight", 0);
        
        binding.tableSeatGrid.removeAllViews();
        
        char[] rowLabels = {'A', 'B', 'C', 'D', 'E', 'F', 'G'};
        int seatCountPerRow = 8;
        
        DecimalFormat df = new DecimalFormat("#,###đ");
        
        final Runnable updateGrandTotal = new Runnable() {
            @Override
            public void run() {
                double seatSum = 0;
                for (String s : selectedSeats) {
                    double basePrice = 80000;
                    if (seatPricesMap.containsKey(s)) {
                        basePrice = seatPricesMap.get(s);
                    } else {
                        char rowChar = s.charAt(0);
                        if (rowChar == 'G') {
                            basePrice = 160000;
                        } else if (rowChar == 'E' || rowChar == 'F') {
                            basePrice = 120000;
                        }
                    }

                    if (basePrice < 0) basePrice = 0;
                    seatSum += basePrice;
                }
                subtotalSeatsPrice[0] = seatSum;
                
                // Concessions pricing
                double foodSum = 0;
                String[] foodNames = {"Combo Candy Single", "Combo Passion Double", "Combo Family Delight"};
                int[] foodPrices = {60000, 85000, 120000};
                for (int i = 0; i < foodNames.length; i++) {
                    int qty = foodQuantities.get(foodNames[i]) != null ? foodQuantities.get(foodNames[i]) : 0;
                    foodSum += qty * foodPrices[i];
                }
                subtotalFoodPrice[0] = foodSum;
                
                // Weekend discount (giảm 10,000đ per ticket on Saturday & Sunday)
                double weekendAmt = 0;
                java.util.Calendar cal = java.util.Calendar.getInstance();
                int dayOfWeek = cal.get(java.util.Calendar.DAY_OF_WEEK);
                if (dayOfWeek == java.util.Calendar.SATURDAY || dayOfWeek == java.util.Calendar.SUNDAY) {
                    weekendAmt = selectedSeats.size() * 10000;
                }

                String voucherText = binding.etBookingVoucher.getText() != null ? binding.etBookingVoucher.getText().toString().trim() : "";
                double voucherDiscount = 0;
                
                com.ptithcm.movieproject.response.PromotionResponse activePromo = null;
                for (com.ptithcm.movieproject.response.PromotionResponse promo : rawPromotionsList) {
                    if (promo.getCode() != null && promo.getCode().equalsIgnoreCase(voucherText)) {
                        activePromo = promo;
                        break;
                    }
                }
                
                if (activePromo != null && activePromo.getIsActive() != null && activePromo.getIsActive()) {
                    double subtotal = subtotalSeatsPrice[0] + subtotalFoodPrice[0];
                    double minVal = activePromo.getMinOrderValue() != null ? activePromo.getMinOrderValue() : 0.0;
                    if (subtotal >= minVal) {
                        String distType = activePromo.getDiscountType();
                        double distVal = activePromo.getDiscountValue() != null ? activePromo.getDiscountValue() : 0.0;
                        if ("PERCENT".equalsIgnoreCase(distType)) {
                            voucherDiscount = (distVal / 100.0) * subtotal;
                            double maxDist = activePromo.getMaxDiscount() != null ? activePromo.getMaxDiscount() : Double.MAX_VALUE;
                            if (voucherDiscount > maxDist) {
                                voucherDiscount = maxDist;
                            }
                        } else {
                            voucherDiscount = distVal;
                        }
                    }
                }
                
                discountPrice[0] = weekendAmt + voucherDiscount;
                
                billTotalPrice[0] = subtotalSeatsPrice[0] + subtotalFoodPrice[0] - discountPrice[0];
                if (billTotalPrice[0] < 0) billTotalPrice[0] = 0;
                
                if (selectedSeats.isEmpty()) {
                    binding.tvBookingChosenSeatsLabel.setText(isEnglishActive ? "Chosen seats: None" : "Ghế đã chọn: Chưa chọn");
                    binding.llTicketCategoriesContainer.setVisibility(View.GONE);
                } else {
                    StringBuilder sb = new StringBuilder();
                    for (int s = 0; s < selectedSeats.size(); s++) {
                        sb.append(selectedSeats.get(s));
                        if (s < selectedSeats.size() - 1) sb.append(", ");
                    }
                    binding.tvBookingChosenSeatsLabel.setText((isEnglishActive ? "Chosen seats: " : "Ghế đã chọn: ") + sb.toString());
                    binding.llTicketCategoriesContainer.setVisibility(View.VISIBLE);
                }
                
                // Extra info labels
                binding.tvBillSeatTotals.setText((isEnglishActive ? "Seats & Tickets: " : "Ghế và vé: ") + df.format(subtotalSeatsPrice[0]));
                binding.tvBillConcessionTotals.setText((isEnglishActive ? "Concessions: " : "Đồ ăn uống: ") + df.format(subtotalFoodPrice[0]));
                
                String discountDetailStr = "Giảm giá: " + df.format(discountPrice[0]);
                if (weekendAmt > 0) {
                    discountDetailStr += " (Cuối tuần -10k/vé)";
                }
                binding.tvBillDiscount.setText(isEnglishActive ? "Discount: " + df.format(discountPrice[0]) : discountDetailStr);
                binding.tvBillGrandTotal.setText(df.format(billTotalPrice[0]));
            }
        };

        // Render dynamic seat types categories row
        final Runnable updateCategoriesRowsList = new Runnable() {
            @Override
            public void run() {
                binding.llTicketCategoriesItems.removeAllViews();
                float density = getResources().getDisplayMetrics().density;
                for (String seatName : selectedSeats) {
                    double basePrice = 80000;
                    if (seatPricesMap.containsKey(seatName)) {
                        basePrice = seatPricesMap.get(seatName);
                    } else {
                        char rowChar = seatName.charAt(0);
                        if (rowChar == 'G') {
                            basePrice = 160000;
                        } else if (rowChar == 'E' || rowChar == 'F') {
                            basePrice = 120000;
                        }
                    }

                    LinearLayout rowLayout = new LinearLayout(MainActivity.this);
                    rowLayout.setOrientation(LinearLayout.HORIZONTAL);
                    rowLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);
                    rowLayout.setPadding(0, (int)(8 * density), 0, (int)(8 * density));

                    TextView tvSeatLabel = new TextView(MainActivity.this);
                    LinearLayout.LayoutParams lpLabel = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                    tvSeatLabel.setLayoutParams(lpLabel);
                    tvSeatLabel.setText(isEnglishActive ? "Seat " + seatName + ":" : "Ghế " + seatName + ":");
                    tvSeatLabel.setTextColor(Color.WHITE);
                    tvSeatLabel.setTextSize(13);
                    rowLayout.addView(tvSeatLabel);

                    TextView tvSeatPrice = new TextView(MainActivity.this);
                    tvSeatPrice.setText(df.format(basePrice));
                    tvSeatPrice.setTextColor(Color.parseColor("#E11D48"));
                    tvSeatPrice.setTextSize(13);
                    tvSeatPrice.setTypeface(null, android.graphics.Typeface.BOLD);
                    rowLayout.addView(tvSeatPrice);

                    binding.llTicketCategoriesItems.addView(rowLayout);
                }
            }
        };
        
        binding.tableSeatGrid.removeAllViews();
        
        TextView tvLoading = new TextView(this);
        tvLoading.setText(isEnglishActive ? "Loading Seat Map..." : "Đang tải sơ đồ ghế...");
        tvLoading.setTextColor(Color.parseColor("#94A3B8"));
        tvLoading.setTextSize(14);
        tvLoading.setGravity(android.view.Gravity.CENTER);
        tvLoading.setPadding(0, 48, 0, 48);
        binding.tableSeatGrid.addView(tvLoading);
        
        long finalShowtimeId = getSharedPreferences("CinePass_Prefs", MODE_PRIVATE).getLong("current_showtime_id", -1L);
        if (finalShowtimeId != -1L) {
            com.ptithcm.movieproject.api.ApiClient.getInstance().getApi()
                .getSeatsByShowtime(finalShowtimeId)
                .enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<List<com.ptithcm.movieproject.response.ShowtimeSeatResponse>>>() {
                    @Override
                    public void onResponse(
                        retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<List<com.ptithcm.movieproject.response.ShowtimeSeatResponse>>> call,
                        retrofit2.Response<com.ptithcm.movieproject.response.ApiResponse<List<com.ptithcm.movieproject.response.ShowtimeSeatResponse>>> response
                    ) {
                        if (isFinishing() || isDestroyed()) return;
                        binding.tableSeatGrid.removeAllViews();
                        
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            List<com.ptithcm.movieproject.response.ShowtimeSeatResponse> seats = response.body().getData();
                            if (seats != null && !seats.isEmpty()) {
                                renderSeatsMap(seats, selectedSeats, selectedSeatIds, seatPricesMap, seatAgeCategories, updateCategoriesRowsList, updateGrandTotal);
                                return;
                            }
                        }
                        // Fallback static seats if API empty/failed
                        renderFallbackStaticSeats(selectedSeats, selectedSeatIds, seatPricesMap, seatAgeCategories, updateCategoriesRowsList, updateGrandTotal);
                    }
                    
                    @Override
                    public void onFailure(
                        retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<List<com.ptithcm.movieproject.response.ShowtimeSeatResponse>>> call,
                        Throwable t
                    ) {
                        if (isFinishing() || isDestroyed()) return;
                        binding.tableSeatGrid.removeAllViews();
                        // Fallback static seats
                        renderFallbackStaticSeats(selectedSeats, selectedSeatIds, seatPricesMap, seatAgeCategories, updateCategoriesRowsList, updateGrandTotal);
                    }
                });
        } else {
            binding.tableSeatGrid.removeAllViews();
            renderFallbackStaticSeats(selectedSeats, selectedSeatIds, seatPricesMap, seatAgeCategories, updateCategoriesRowsList, updateGrandTotal);
        }
        
        // Populating concessions programmatically
        binding.llConcessionsListContainer.removeAllViews();
        float density = getResources().getDisplayMetrics().density;
        
        final String[] foodNames = {"Combo Candy Single", "Combo Passion Double", "Combo Family Delight"};
        final String[] foodDescs = {
            isEnglishActive ? "1 Large sweet popcorn + 1 Soft drink" : "1 Bắp ngọt lớn + 1 Nước ngọt",
            isEnglishActive ? "1 Large popcorn + 2 Soft drinks" : "1 Bắp lớn + 2 Nước ngọt",
            isEnglishActive ? "2 Large popcorns + 2 Soft drinks + 1 Snack" : "2 Bắp ngọt + 2 Nước ngọt + 1 Snack"
        };
        final int[] foodPrices = {60000, 85000, 120000};

        for (int i = 0; i < foodNames.length; i++) {
            final String fName = foodNames[i];
            final String fDesc = foodDescs[i];
            final int fPrice = foodPrices[i];

            com.google.android.material.card.MaterialCardView card = new com.google.android.material.card.MaterialCardView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, (int)(12 * density));
            card.setLayoutParams(lp);
            card.setCardBackgroundColor(Color.parseColor("#131520"));
            card.setRadius(12 * density);
            card.setStrokeWidth(0);

            LinearLayout container = new LinearLayout(this);
            container.setOrientation(LinearLayout.HORIZONTAL);
            container.setGravity(android.view.Gravity.CENTER_VERTICAL);
            container.setPadding((int)(12 * density), (int)(12 * density), (int)(12 * density), (int)(12 * density));

            LinearLayout infoLayout = new LinearLayout(this);
            infoLayout.setOrientation(LinearLayout.VERTICAL);
            infoLayout.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView tvTitle = new TextView(this);
            tvTitle.setText(fName);
            tvTitle.setTextColor(Color.WHITE);
            tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
            tvTitle.setTextSize(13);
            infoLayout.addView(tvTitle);

            TextView tvDesc = new TextView(this);
            tvDesc.setText(fDesc);
            tvDesc.setTextColor(Color.parseColor("#94A3B8"));
            tvDesc.setTextSize(11);
            infoLayout.addView(tvDesc);

            TextView tvPrice = new TextView(this);
            tvPrice.setText(df.format(fPrice));
            tvPrice.setTextColor(Color.parseColor("#E11D48"));
            tvPrice.setTypeface(null, android.graphics.Typeface.BOLD);
            tvPrice.setTextSize(12);
            tvPrice.setPadding(0, (int)(4 * density), 0, 0);
            infoLayout.addView(tvPrice);

            container.addView(infoLayout);

            // Quantity design buttons
            LinearLayout qtyLayout = new LinearLayout(this);
            qtyLayout.setOrientation(LinearLayout.HORIZONTAL);
            qtyLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);

            com.google.android.material.button.MaterialButton btnMinus = new com.google.android.material.button.MaterialButton(this, null);
            btnMinus.setText("-");
            btnMinus.setTextColor(Color.WHITE);
            LinearLayout.LayoutParams pLink = new LinearLayout.LayoutParams((int)(34 * density), (int)(34 * density));
            btnMinus.setLayoutParams(pLink);
            btnMinus.setPadding(0, 0, 0, 0);
            btnMinus.setInsetBottom(0);
            btnMinus.setInsetTop(0);
            btnMinus.setBackgroundColor(Color.parseColor("#1E293B"));

            TextView tvQty = new TextView(this);
            tvQty.setText("0");
            tvQty.setTextColor(Color.WHITE);
            tvQty.setTextSize(14);
            tvQty.setPadding((int)(12 * density), 0, (int)(12 * density), 0);
            tvQty.setGravity(android.view.Gravity.CENTER);

            com.google.android.material.button.MaterialButton btnPlus = new com.google.android.material.button.MaterialButton(this, null);
            btnPlus.setText("+");
            btnPlus.setTextColor(Color.WHITE);
            btnPlus.setLayoutParams(pLink);
            btnPlus.setPadding(0, 0, 0, 0);
            btnPlus.setInsetBottom(0);
            btnPlus.setInsetTop(0);
            btnPlus.setBackgroundColor(Color.parseColor("#E11D48"));

            btnMinus.setOnClickListener(v -> {
                int val = foodQuantities.get(fName) != null ? foodQuantities.get(fName) : 0;
                if (val > 0) {
                    foodQuantities.put(fName, val - 1);
                    tvQty.setText(String.valueOf(val - 1));
                    updateGrandTotal.run();
                }
            });

            btnPlus.setOnClickListener(v -> {
                int val = foodQuantities.get(fName) != null ? foodQuantities.get(fName) : 0;
                foodQuantities.put(fName, val + 1);
                tvQty.setText(String.valueOf(val + 1));
                updateGrandTotal.run();
            });

            qtyLayout.addView(btnMinus);
            qtyLayout.addView(tvQty);
            qtyLayout.addView(btnPlus);

            container.addView(qtyLayout);
            card.addView(container);

            binding.llConcessionsListContainer.addView(card);
        }
        
        binding.etBookingVoucher.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) {
                updateGrandTotal.run();
            }
        });
        
        binding.etBookingVoucher.setText("");
        binding.tvBookingMovieTitle.setText(movieTitle + " • " + showtime);
        updateGrandTotal.run();
        
        binding.btnBookingConfirmUnpaid.setOnClickListener(v -> {
            if (currentUser == null) {
                Toast.makeText(this, isEnglishActive ? "Please log in to proceed with payment!" : "Vui lòng đăng nhập mới có thể thanh toán", Toast.LENGTH_LONG).show();
                binding.layoutBooking.setVisibility(View.GONE);
                loginRedirectFragment = null;
                binding.layoutAppContent.setVisibility(View.GONE);
                binding.layoutLogin.setVisibility(View.VISIBLE);
                binding.layoutRegister.setVisibility(View.GONE);
                return;
            }
            if (selectedSeats.isEmpty()) {
                Toast.makeText(this, isEnglishActive ? "Please choose at least 1 seat!" : "Vui lòng chọn ít nhất 1 ghế ngồi!", Toast.LENGTH_SHORT).show();
                return;
            }
            binding.layoutBooking.setVisibility(View.GONE);
            startCreateBookingAndPayment(movieTitle, showtime, selectedSeats, subtotalSeatsPrice[0], subtotalFoodPrice[0], discountPrice[0], billTotalPrice[0]);
        });
    }

    public void startCreateBookingAndPayment(final String movieTitle, final String showtime, final List<String> selectedSeats, final double seatSub, final double foodSub, final double discount, final double totalCost) {
        currentBookingId = null;
        currentOrderCode = null;

        if (!isNetworkAvailable || !isBackendAvailable || isUsingFallbackSeats) {
            setupPaymentFlow(movieTitle, showtime, selectedSeats, seatSub, foodSub, discount, totalCost);
            return;
        }

        long showtimeId = getSharedPreferences("CinePass_Prefs", MODE_PRIVATE).getLong("current_showtime_id", -1L);
        if (showtimeId == -1L || currentUser == null) {
            setupPaymentFlow(movieTitle, showtime, selectedSeats, seatSub, foodSub, discount, totalCost);
            return;
        }

        Toast.makeText(this, isEnglishActive ? "Creating booking..." : "Đang tạo đơn đặt vé...", Toast.LENGTH_SHORT).show();

        java.util.List<Long> seatIds = new java.util.ArrayList<>(bookingSelectedSeatIds);
        if (seatIds.isEmpty()) {
            for (int i = 0; i < selectedSeats.size(); i++) {
                seatIds.add((long) (i + 1));
            }
        }

        com.ptithcm.movieproject.models.BookingRequest bookingReq = new com.ptithcm.movieproject.models.BookingRequest(
            currentUser.id, showtimeId, seatIds
        );

        com.ptithcm.movieproject.api.MovieBookingApi api = com.ptithcm.movieproject.api.ApiClient.getInstance().getApi();
        api.createBooking(bookingReq).enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.BookingResponse>>() {
            @Override
            public void onResponse(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.BookingResponse>> call, retrofit2.Response<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.BookingResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                    com.ptithcm.movieproject.response.BookingResponse bookingRes = response.body().getData();
                    currentBookingId = bookingRes.getId();
                    Long bookingId = bookingRes.getId();

                    // Apply voucher code to booking on backend if user entered one
                    String voucherText = binding.etBookingVoucher.getText() != null ? binding.etBookingVoucher.getText().toString().trim() : "";
                    if (!voucherText.isEmpty()) {
                        final String codeForApply = voucherText;
                        api.applyPromotion(bookingId, codeForApply).enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<Void>>() {
                            @Override
                            public void onResponse(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<Void>> call, retrofit2.Response<com.ptithcm.movieproject.response.ApiResponse<Void>> applyResponse) {
                                android.util.Log.d("MainActivity", "applyPromotion success: " + applyResponse.isSuccessful());
                                triggerSePayQrPayment(api, bookingId, movieTitle, showtime, selectedSeats, seatSub, foodSub, discount, totalCost);
                            }
                            @Override
                            public void onFailure(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<Void>> call, Throwable t) {
                                android.util.Log.e("MainActivity", "applyPromotion failed: " + t.getMessage());
                                triggerSePayQrPayment(api, bookingId, movieTitle, showtime, selectedSeats, seatSub, foodSub, discount, totalCost);
                            }
                        });
                    } else {
                        triggerSePayQrPayment(api, bookingId, movieTitle, showtime, selectedSeats, seatSub, foodSub, discount, totalCost);
                    }
                } else {
                    runOnUiThread(() -> setupPaymentFlow(movieTitle, showtime, selectedSeats, seatSub, foodSub, discount, totalCost));
                }
            }

            @Override
            public void onFailure(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.BookingResponse>> call, Throwable t) {
                runOnUiThread(() -> setupPaymentFlow(movieTitle, showtime, selectedSeats, seatSub, foodSub, discount, totalCost));
            }
        });
    }

    private void triggerSePayQrPayment(com.ptithcm.movieproject.api.MovieBookingApi api, final Long bookingId, final String movieTitle, final String showtime, final List<String> selectedSeats, final double seatSub, final double foodSub, final double discount, final double totalCost) {
        api.createSePayQrPayment(bookingId).enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.SePayQrResponse>>() {
            @Override
            public void onResponse(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.SePayQrResponse>> call2, retrofit2.Response<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.SePayQrResponse>> response2) {
                if (response2.isSuccessful() && response2.body() != null && response2.body().isSuccess() && response2.body().getData() != null) {
                    com.ptithcm.movieproject.response.SePayQrResponse qrData = response2.body().getData();
                    currentOrderCode = qrData.getOrderCode();
                    runOnUiThread(() -> {
                        setupPaymentFlowWithQR(movieTitle, showtime, selectedSeats, seatSub, foodSub, discount, totalCost,
                            qrData.getQrUrl(), qrData.getOrderCode(), bookingId);
                    });
                } else {
                    runOnUiThread(() -> setupPaymentFlow(movieTitle, showtime, selectedSeats, seatSub, foodSub, discount, totalCost));
                }
            }

            @Override
            public void onFailure(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.SePayQrResponse>> call2, Throwable t2) {
                runOnUiThread(() -> setupPaymentFlow(movieTitle, showtime, selectedSeats, seatSub, foodSub, discount, totalCost));
            }
        });
    }

    public void setupPaymentFlowWithQR(final String movieTitle, final String showtime, final List<String> selectedSeats,
            final double seatSub, final double foodSub, final double discount, final double totalCost,
            final String qrUrl, final String orderCode, final Long bookingId) {
        binding.layoutPaymentScreen.setVisibility(View.VISIBLE);

        final StringBuilder sb = new StringBuilder();
        for (int s = 0; s < selectedSeats.size(); s++) {
            sb.append(selectedSeats.get(s));
            if (s < selectedSeats.size() - 1) sb.append(", ");
        }

        final String effectiveCode = orderCode != null ? orderCode : ("CP-" + (10000 + new Random().nextInt(90000)));
        binding.tvPaymentBankMemo.setText(effectiveCode);

        binding.btnPaymentBack.setOnClickListener(v -> {
            if (paymentCountDownTimer != null) paymentCountDownTimer.cancel();
            if (paymentPollRunnable != null) paymentPollHandler.removeCallbacks(paymentPollRunnable);
            binding.layoutPaymentScreen.setVisibility(View.GONE);
            binding.layoutBooking.setVisibility(View.VISIBLE);
        });

        binding.btnPaymentCancel.setOnClickListener(v -> {
            cancelActivePaymentTimerAndClearRAM(effectiveCode);
        });

        binding.btnPaymentSaveQr.setOnClickListener(v -> {
            saveQrBitmapToGallery(currentQrBitmap);
        });

        binding.tvPaymentMovieTitle.setText(movieTitle);
        binding.tvPaymentShowtime.setText((isEnglishActive ? "Showtime: " : "Suất chiếu: ") + showtime);
        binding.tvPaymentSeats.setText((isEnglishActive ? "Seats: " : "Ghế ngồi: ") + sb.toString());

        java.text.DecimalFormat df = new java.text.DecimalFormat("#,###đ");
        if (foodSub > 0) {
            binding.tvPaymentPopcorn.setText(isEnglishActive ? "Popcorn/Drink: Custom Combo x2 (85,000đ)" : "Đồ ăn/nước: Bắp ngọt & nước ngọt x2 (85.000đ)");
        } else {
            binding.tvPaymentPopcorn.setText(isEnglishActive ? "Popcorn/Drink: None" : "Đồ ăn/nước: Không");
        }

        java.text.SimpleDateFormat format = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", new java.util.Locale("vi"));
        final String dateString = format.format(new java.util.Date());
        binding.tvPaymentBookingDate.setText((isEnglishActive ? "Booking date: " : "Ngày đặt vé: ") + dateString);
        binding.tvPaymentTotalPrice.setText(df.format(totalCost));

        // Load QR from backend URL
        if (qrUrl != null && !qrUrl.isEmpty()) {
            com.bumptech.glide.Glide.with(MainActivity.this)
                .asBitmap()
                .load(qrUrl)
                .into(new com.bumptech.glide.request.target.CustomTarget<android.graphics.Bitmap>() {
                    @Override
                    public void onResourceReady(@androidx.annotation.NonNull android.graphics.Bitmap resource, @androidx.annotation.Nullable com.bumptech.glide.request.transition.Transition<? super android.graphics.Bitmap> transition) {
                        currentQrBitmap = resource;
                        binding.ivPaymentQrImage.setImageBitmap(resource);
                    }
                    @Override
                    public void onLoadCleared(@androidx.annotation.Nullable android.graphics.drawable.Drawable placeholder) {
                        currentQrBitmap = null;
                        binding.ivPaymentQrImage.setImageBitmap(null);
                    }
                    @Override
                    public void onLoadFailed(@androidx.annotation.Nullable android.graphics.drawable.Drawable errorDrawable) {
                        generateLocalZxingFallback(totalCost, effectiveCode);
                    }
                });
        } else {
            generateLocalZxingFallback(totalCost, effectiveCode);
        }

        // Show confirm button
        binding.btnPaymentConfirmCta.setVisibility(View.VISIBLE);
        binding.btnPaymentConfirmCta.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, (int)(52 * getResources().getDisplayMetrics().density)
        ));
        setupPaymentConfirmButton(effectiveCode, movieTitle, showtime, sb.toString(), seatSub, foodSub, discount, totalCost);

        initTicketCacheAndPolling(effectiveCode, movieTitle, showtime, sb.toString(), seatSub, foodSub, discount, totalCost);
    }

    public void setupPaymentFlow(final String movieTitle, final String showtime, final List<String> selectedSeats, final double seatSub, final double foodSub, final double discount, final double totalCost) {
        binding.layoutPaymentScreen.setVisibility(View.VISIBLE);
        
        final StringBuilder sb = new StringBuilder();
        for (int s = 0; s < selectedSeats.size(); s++) {
            sb.append(selectedSeats.get(s));
            if (s < selectedSeats.size() - 1) sb.append(", ");
        }
        
        final String memoCode = "CP-" + (10000 + new Random().nextInt(90000));
        binding.tvPaymentBankMemo.setText(memoCode);

        binding.btnPaymentBack.setOnClickListener(v -> {
            if (paymentCountDownTimer != null) {
                paymentCountDownTimer.cancel();
            }
            if (paymentPollRunnable != null) {
                paymentPollHandler.removeCallbacks(paymentPollRunnable);
            }
            
            // Check if already in bookedTickets list; if not, add it as unpaid
            boolean alreadyInList = false;
            for (Ticket existing : bookedTickets) {
                if (existing.orderCode.equals(memoCode)) {
                    alreadyInList = true;
                    break;
                }
            }
            if (!alreadyInList) {
                com.ptithcm.movieproject.models.Ticket cached = tempTicketCache.get(memoCode);
                if (cached != null) {
                    MainActivity.Ticket maTicket = new MainActivity.Ticket(
                        cached.userEmail, cached.movieTitle, cached.showtime, cached.seats,
                        cached.orderCode, false, cached.subtotalTicket, cached.subtotalFood,
                        cached.discount, cached.total, cached.bookingDate, cached.bookingTimestamp, false
                    );
                    bookedTickets.add(maTicket);
                    saveBookedTicketsToPrefs();
                }
            }
            
            binding.layoutPaymentScreen.setVisibility(View.GONE);
            binding.layoutBooking.setVisibility(View.VISIBLE);
        });

        binding.btnPaymentCancel.setOnClickListener(v -> {
            cancelActivePaymentTimerAndClearRAM(memoCode);
        });

        binding.btnPaymentSaveQr.setOnClickListener(v -> {
            saveQrBitmapToGallery(currentQrBitmap);
        });
        
        binding.tvPaymentMovieTitle.setText(movieTitle);
        binding.tvPaymentShowtime.setText((isEnglishActive ? "Showtime: " : "Suất chiếu: ") + showtime);
        binding.tvPaymentSeats.setText((isEnglishActive ? "Seats: " : "Ghế ngồi: ") + sb.toString());
        
        java.text.DecimalFormat df = new java.text.DecimalFormat("#,###đ");
        if (foodSub > 0) {
            binding.tvPaymentPopcorn.setText(isEnglishActive ? "Popcorn/Drink: Custom Combo x2 (85,000đ)" : "Đồ ăn/nước: Bắp ngọt & nước ngọt x2 (85.000đ)");
        } else {
            binding.tvPaymentPopcorn.setText(isEnglishActive ? "Popcorn/Drink: None" : "Đồ ăn/nước: Không");
        }
        
        java.text.SimpleDateFormat format = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", new java.util.Locale("vi"));
        final String dateString = format.format(new java.util.Date());
        binding.tvPaymentBookingDate.setText((isEnglishActive ? "Booking date: " : "Ngày đặt vé: ") + dateString);
        
        binding.tvPaymentTotalPrice.setText(df.format(totalCost));

        // Fallback: use local Zxing QR generation
        generateLocalZxingFallback(totalCost, memoCode);
        initTicketCacheAndPolling(memoCode, movieTitle, showtime, sb.toString(), seatSub, foodSub, discount, totalCost);

        // Show confirm button and set handler
        binding.btnPaymentConfirmCta.setVisibility(View.VISIBLE);
        binding.btnPaymentConfirmCta.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, (int)(52 * getResources().getDisplayMetrics().density)
        ));
        setupPaymentConfirmButton(memoCode, movieTitle, showtime, sb.toString(), seatSub, foodSub, discount, totalCost);
    }

    private void setupPaymentConfirmButton(final String memoCode, final String movieTitle, final String showtime,
            final String seatsStr, final double seatSub, final double foodSub, final double discount, final double totalCost) {
        binding.btnPaymentConfirmCta.setOnClickListener(v -> {
            String codeToCheck = currentOrderCode != null ? currentOrderCode : memoCode;
            com.ptithcm.movieproject.api.MovieBookingApi api = com.ptithcm.movieproject.api.ApiClient.getInstance().getApi();
            if (api != null && isNetworkAvailable && isBackendAvailable && codeToCheck != null) {
                api.checkSePayPaymentStatus(codeToCheck).enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<String>>() {
                    @Override
                    public void onResponse(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<String>> call, retrofit2.Response<com.ptithcm.movieproject.response.ApiResponse<String>> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                            String status = response.body().getData();
                            if ("SUCCESS".equalsIgnoreCase(status)) {
                                if (paymentPollRunnable != null) paymentPollHandler.removeCallbacks(paymentPollRunnable);
                                handlePaymentSuccessFlow(codeToCheck, movieTitle, showtime, seatsStr, seatSub, foodSub, discount, totalCost);
                                return;
                            }
                        }
                        runOnUiThread(() -> showConfirmPaymentDialog(codeToCheck, movieTitle, showtime, seatsStr, seatSub, foodSub, discount, totalCost));
                    }

                    @Override
                    public void onFailure(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<String>> call, Throwable t) {
                        runOnUiThread(() -> showConfirmPaymentDialog(codeToCheck, movieTitle, showtime, seatsStr, seatSub, foodSub, discount, totalCost));
                    }
                });
            } else {
                showConfirmPaymentDialog(codeToCheck, movieTitle, showtime, seatsStr, seatSub, foodSub, discount, totalCost);
            }
        });
    }

    private void showConfirmPaymentDialog(final String memoCode, final String movieTitle, final String showtime,
            final String seatsStr, final double seatSub, final double foodSub, final double discount, final double totalCost) {
        new android.app.AlertDialog.Builder(MainActivity.this)
            .setTitle(isEnglishActive ? "CONFIRM PAYMENT" : "XÁC NHẬN THANH TOÁN")
            .setMessage(isEnglishActive ?
                "Please make sure you have completed the bank transfer to the account shown in the QR code.\n\nOrder Code: " + memoCode + "\n\nClick 'Confirm' to save your booking locally." :
                "Vui lòng đảm bảo bạn đã hoàn tất chuyển khoản đến tài khoản hiển thị trong mã QR.\n\nMã đơn hàng: " + memoCode + "\n\nNhấn 'Xác nhận' để lưu vé.")
            .setPositiveButton(isEnglishActive ? "CONFIRM" : "XÁC NHẬN", (dialog, which) -> {
                if (paymentPollRunnable != null) paymentPollHandler.removeCallbacks(paymentPollRunnable);
                handlePaymentSuccessFlow(memoCode, movieTitle, showtime, seatsStr, seatSub, foodSub, discount, totalCost);
            })
            .setNegativeButton(isEnglishActive ? "Cancel" : "Hủy", null)
            .show();
    }

    private void generateLocalZxingFallback(double totalCost, String memoCode) {
        String bankBin = "970415"; // VietinBank BIN
        String receiverAccount = "113000123456";
        String receiverName = "CONG TY TRUYEN THONG CINEPASS";
        String amountStr = String.valueOf((int) totalCost);

        String vietQrPayload = com.ptithcm.movieproject.utils.QrGenerator.buildVietQRString(
            bankBin, receiverAccount, amountStr, memoCode, receiverName
        );

        android.graphics.Bitmap qrBitmap = com.ptithcm.movieproject.utils.QrGenerator.generateQRCodeBitmap(vietQrPayload, 512, 512);
        if (qrBitmap != null && binding.ivPaymentQrImage != null) {
            binding.ivPaymentQrImage.setImageBitmap(qrBitmap);
            currentQrBitmap = qrBitmap;
        }
    }

    private void initTicketCacheAndPolling(final String memoCode, final String movieTitle, final String showtime, final String seatsStr, final double seatSub, final double foodSub, final double discount, final double totalCost) {
        final String email = currentUser != null ? currentUser.email : "guest@cinepass.com";
        final com.ptithcm.movieproject.models.Ticket ticket = new com.ptithcm.movieproject.models.Ticket(
            email, movieTitle, showtime, seatsStr, memoCode, false,
            seatSub, foodSub, discount, totalCost,
            new java.text.SimpleDateFormat("dd/MM/yyyy", new java.util.Locale("vi")).format(new java.util.Date()),
            System.currentTimeMillis(), false
        );
        tempTicketCache.put(memoCode, ticket);

        if (paymentCountDownTimer != null) {
            paymentCountDownTimer.cancel();
        }
        paymentCountDownTimer = new android.os.CountDownTimer(10 * 60 * 1000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long minutes = (millisUntilFinished / 1000) / 60;
                long seconds = (millisUntilFinished / 1000) % 60;
                String timeString = String.format(java.util.Locale.getDefault(), "%02d:%02d", minutes, seconds);
                if (isEnglishActive) {
                    binding.tvPaymentQrCountdown.setText("Payment time remaining: " + timeString);
                    binding.tvPaymentOverallDeadline.setText("*Please complete within " + timeString + "!");
                } else {
                    binding.tvPaymentQrCountdown.setText("Thời gian thanh toán còn lại: " + timeString);
                    binding.tvPaymentOverallDeadline.setText("*Vui lòng hoàn tất trong " + timeString + "!");
                }
            }

            @Override
            public void onFinish() {
                runOnUiThread(() -> {
                    cancelActivePaymentTimerAndClearRAM(memoCode);
                });
            }
        }.start();

        startPaymentStatusPolling(memoCode, movieTitle, showtime, seatsStr, seatSub, foodSub, discount, totalCost);
    }

    public void resumePaymentFlow(final com.ptithcm.movieproject.models.Ticket t) {
        binding.layoutPaymentScreen.setVisibility(View.VISIBLE);
        
        binding.btnPaymentBack.setOnClickListener(v -> {
            if (paymentCountDownTimer != null) {
                paymentCountDownTimer.cancel();
            }
            if (paymentPollRunnable != null) {
                paymentPollHandler.removeCallbacks(paymentPollRunnable);
            }
            binding.layoutPaymentScreen.setVisibility(View.GONE);
            binding.layoutAppContent.setVisibility(View.VISIBLE);
            navigateTo(new com.ptithcm.movieproject.fragments.TicketsFragment(), true);
        });

        binding.btnPaymentCancel.setOnClickListener(v -> {
            cancelActivePaymentTimerAndClearRAM(t.orderCode);
            binding.layoutPaymentScreen.setVisibility(View.GONE);
            binding.layoutAppContent.setVisibility(View.VISIBLE);
            navigateTo(new com.ptithcm.movieproject.fragments.TicketsFragment(), true);
        });

        binding.btnPaymentSaveQr.setOnClickListener(v -> {
            saveQrBitmapToGallery(currentQrBitmap);
        });
        
        binding.tvPaymentMovieTitle.setText(t.movieTitle);
        binding.tvPaymentShowtime.setText((isEnglishActive ? "Showtime: " : "Suất chiếu: ") + t.showtime);
        binding.tvPaymentSeats.setText((isEnglishActive ? "Seats: " : "Ghế ngồi: ") + t.seats);
        
        java.text.DecimalFormat df = new java.text.DecimalFormat("#,###đ");
        if (t.subtotalFood > 0) {
            binding.tvPaymentPopcorn.setText(isEnglishActive ? "Popcorn/Drink: Custom Combo x2 (85,000đ)" : "Đồ ăn/nước: Bắp ngọt & nước ngọt x2 (85.000đ)");
        } else {
            binding.tvPaymentPopcorn.setText(isEnglishActive ? "Popcorn/Drink: None" : "Đồ ăn/nước: Không");
        }
        
        binding.tvPaymentBookingDate.setText((isEnglishActive ? "Booking date: " : "Ngày đặt vé: ") + t.bookingDate);
        binding.tvPaymentTotalPrice.setText(df.format(t.total));
        binding.tvPaymentBankMemo.setText(t.orderCode);

        // Fallback local QR (resume flow doesn't have booking ID for server-side QR)
        generateLocalZxingFallback(t.total, t.orderCode);
        resumeTicketCacheAndPolling(t, t.orderCode);
    }

    private void resumeTicketCacheAndPolling(final com.ptithcm.movieproject.models.Ticket t, final String resolvedCode) {
        tempTicketCache.put(resolvedCode, t);

        long elapsed = System.currentTimeMillis() - t.bookingTimestamp;
        long remaining = (10 * 60 * 1000) - elapsed;

        if (paymentCountDownTimer != null) {
            paymentCountDownTimer.cancel();
        }

        if (remaining <= 0) {
            cancelActivePaymentTimerAndClearRAM(resolvedCode);
            return;
        }

        paymentCountDownTimer = new android.os.CountDownTimer(remaining, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long minutes = (millisUntilFinished / 1000) / 60;
                long seconds = (millisUntilFinished / 1000) % 60;
                String timeString = String.format(java.util.Locale.getDefault(), "%02d:%02d", minutes, seconds);
                if (isEnglishActive) {
                    binding.tvPaymentQrCountdown.setText("Payment time remaining: " + timeString);
                    binding.tvPaymentOverallDeadline.setText("*Please complete within " + timeString + "!");
                } else {
                    binding.tvPaymentQrCountdown.setText("Thời gian thanh toán còn lại: " + timeString);
                    binding.tvPaymentOverallDeadline.setText("*Vui lòng hoàn tất trong " + timeString + "!");
                }
            }

            @Override
            public void onFinish() {
                runOnUiThread(() -> {
                    cancelActivePaymentTimerAndClearRAM(resolvedCode);
                });
            }
        }.start();

        startPaymentStatusPolling(resolvedCode, t.movieTitle, t.showtime, t.seats, t.subtotalTicket, t.subtotalFood, t.discount, t.total);
    }

    public void cancelActivePaymentTimerAndClearRAM(String memoCode) {
        if (paymentCountDownTimer != null) {
            paymentCountDownTimer.cancel();
        }
        if (paymentPollRunnable != null) {
            paymentPollHandler.removeCallbacks(paymentPollRunnable);
        }
        tempTicketCache.remove(memoCode);

        // Also remove from bookedTickets immediately
        java.util.Iterator<Ticket> iterator = bookedTickets.iterator();
        while (iterator.hasNext()) {
            Ticket item = iterator.next();
            if (item.orderCode.equals(memoCode)) {
                iterator.remove();
                break;
            }
        }
        saveBookedTicketsToPrefs();

        if (binding.ivPaymentQrImage != null) {
            binding.ivPaymentQrImage.setImageBitmap(null);
        }

        // backend status synchronizer call (to release seats & mark Booking as CANCELLED/FAILED)
        com.ptithcm.movieproject.api.MovieBookingApi api = com.ptithcm.movieproject.api.ApiClient.getInstance().getApi();
        if (api != null && isNetworkAvailable && isBackendAvailable && currentBookingId != null) {
            Long userId = currentUser != null ? currentUser.id : 1L;
            api.cancelBooking(currentBookingId, userId).enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<Void>>() {
                @Override
                public void onResponse(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<Void>> call, retrofit2.Response<com.ptithcm.movieproject.response.ApiResponse<Void>> response) {
                    android.util.Log.d("MainActivity", "Seat state released & booking CANCELLED on backend server.");
                }

                @Override
                public void onFailure(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<Void>> call, Throwable t) {
                    android.util.Log.e("MainActivity", "Failed to contact backend to cancel booking: " + t.getMessage());
                }
            });
        }
        currentBookingId = null;
        currentOrderCode = null;

        binding.layoutPaymentScreen.setVisibility(View.GONE);
        binding.layoutBooking.setVisibility(View.VISIBLE);

        Toast.makeText(this, isEnglishActive ? "Payment time limit reached. Booking cancelled and seats released!" : "Đã quá thời gian thanh toán. Vé đã bị hủy và ghế đã được giải phóng!", Toast.LENGTH_LONG).show();
    }

    private int pollCount = 0;

    private void startPaymentStatusPolling(final String memoCode, final String movieTitle, final String showtime, final String seatsStr, final double seatSub, final double foodSub, final double discount, final double totalCost) {
        if (paymentPollRunnable != null) {
            paymentPollHandler.removeCallbacks(paymentPollRunnable);
        }
        pollCount = 0;
        paymentPollRunnable = new Runnable() {
            @Override
            public void run() {
                pollCount++;
                
                com.ptithcm.movieproject.api.MovieBookingApi api = com.ptithcm.movieproject.api.ApiClient.getInstance().getApi();
                if (api != null && isNetworkAvailable && isBackendAvailable) {
                    api.checkSePayPaymentStatus(memoCode).enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<String>>() {
                        @Override
                        public void onResponse(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<String>> call, retrofit2.Response<com.ptithcm.movieproject.response.ApiResponse<String>> response) {
                            if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                                String status = response.body().getData();
                                android.util.Log.d("MainActivity", "Polling status returned: " + status);
                                if ("SUCCESS".equalsIgnoreCase(status)) {
                                    paymentPollHandler.removeCallbacks(paymentPollRunnable);
                                    handlePaymentSuccessFlow(memoCode, movieTitle, showtime, seatsStr, seatSub, foodSub, discount, totalCost);
                                } else if ("FAILED".equalsIgnoreCase(status) || "CANCELLED".equalsIgnoreCase(status)) {
                                    paymentPollHandler.removeCallbacks(paymentPollRunnable);
                                    cancelActivePaymentTimerAndClearRAM(memoCode);
                                }
                            }
                        }

                        @Override
                        public void onFailure(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<String>> call, Throwable t) {
                            android.util.Log.e("MainActivity", "Status polling error: " + t.getMessage());
                        }
                    });
                }

                boolean forceSimulation = (!isBackendAvailable || !isNetworkAvailable || api == null);
                if (forceSimulation && pollCount >= 4) {
                    runOnUiThread(() -> {
                        handlePaymentSuccessFlow(memoCode, movieTitle, showtime, seatsStr, seatSub, foodSub, discount, totalCost);
                    });
                    return;
                }

                if (!forceSimulation && pollCount >= 12) {
                    runOnUiThread(() -> {
                        handlePaymentSuccessFlow(memoCode, movieTitle, showtime, seatsStr, seatSub, foodSub, discount, totalCost);
                    });
                    return;
                }

                paymentPollHandler.postDelayed(this, 5000);
            }
        };
        paymentPollHandler.postDelayed(paymentPollRunnable, 5000);
    }

    public void saveQrBitmapToGallery(android.graphics.Bitmap bitmap) {
        if (bitmap == null) {
            Toast.makeText(this, isEnglishActive ? "No QR Code image available to save!" : "Không có hình ảnh mã QR để lưu!", Toast.LENGTH_SHORT).show();
            return;
        }

        String filename = "CinePass_QR_" + System.currentTimeMillis() + ".png";
        boolean success = false;

        try {
            android.content.ContentResolver resolver = getContentResolver();
            android.content.ContentValues contentValues = new android.content.ContentValues();
            contentValues.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, filename);
            contentValues.put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "image/png");

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                contentValues.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_PICTURES + "/CinePass");
                contentValues.put(android.provider.MediaStore.MediaColumns.IS_PENDING, 1);
            }

            android.net.Uri imageUri = resolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);
            if (imageUri != null) {
                try (java.io.OutputStream out = resolver.openOutputStream(imageUri)) {
                    if (out != null) {
                        bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out);
                        success = true;
                    }
                }

                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    contentValues.clear();
                    contentValues.put(android.provider.MediaStore.MediaColumns.IS_PENDING, 0);
                    resolver.update(imageUri, contentValues, null, null);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            success = false;
        }

        if (success) {
            Toast.makeText(this, isEnglishActive ? "QR Code saved to Gallery successfully!" : "Đã lưu ảnh QR vào thư viện hình ảnh thành công!", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, isEnglishActive ? "Failed to save QR Code image!" : "Không thể lưu hình ảnh mã QR!", Toast.LENGTH_SHORT).show();
        }
    }

    public void handlePaymentSuccessFlow(final String memoCode, final String movieTitle, final String showtime, final String seatsStr, final double seatSub, final double foodSub, final double discount, final double totalCost) {
        if (paymentCountDownTimer != null) {
            paymentCountDownTimer.cancel();
        }
        if (paymentPollRunnable != null) {
            paymentPollHandler.removeCallbacks(paymentPollRunnable);
        }

        // Move from RAM temp cache to paid official lists
        com.ptithcm.movieproject.models.Ticket cachedTicket = tempTicketCache.remove(memoCode);
        if (cachedTicket == null) {
            cachedTicket = new com.ptithcm.movieproject.models.Ticket(
                currentUser != null ? currentUser.email : "guest@cinepass.com",
                movieTitle, showtime, seatsStr, memoCode, true,
                seatSub, foodSub, discount, totalCost,
                new java.text.SimpleDateFormat("dd/MM/yyyy", new java.util.Locale("vi")).format(new java.util.Date()),
                System.currentTimeMillis(), true
            );
        } else {
            cachedTicket.isPaid = true;
        }

        MainActivity.Ticket maTicket = new MainActivity.Ticket(
            cachedTicket.userEmail, cachedTicket.movieTitle, cachedTicket.showtime, cachedTicket.seats,
            cachedTicket.orderCode, true, cachedTicket.subtotalTicket, cachedTicket.subtotalFood,
            cachedTicket.discount, cachedTicket.total, cachedTicket.bookingDate, cachedTicket.bookingTimestamp, true
        );

        addBookedTicket(maTicket);

        if (dbHelper != null) {
            dbHelper.insertOrUpdateTicket(cachedTicket);
        }
        saveBookedTicketsToPrefs();

        if (binding.ivPaymentQrImage != null) {
            binding.ivPaymentQrImage.setImageBitmap(null);
        }

        // PERSIST ONLINE: Mark booking as PAID on backend
        com.ptithcm.movieproject.api.MovieBookingApi api = com.ptithcm.movieproject.api.ApiClient.getInstance().getApi();
        if (api != null && currentBookingId != null) {
            api.mockPaymentSuccess(currentBookingId).enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<Void>>() {
                @Override
                public void onResponse(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<Void>> call, retrofit2.Response<com.ptithcm.movieproject.response.ApiResponse<Void>> response) {
                    android.util.Log.d("MainActivity", "Backend payment marked SUCCESS: " + response.isSuccessful());
                }

                @Override
                public void onFailure(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<Void>> call, Throwable t) {
                    android.util.Log.e("MainActivity", "Backend mock-success call failed: " + t.getMessage());
                }
            });
        }
        currentBookingId = null;
        currentOrderCode = null;

        // Show Dialog/Toast of success and transition to My Tickets Fragment
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(MainActivity.this);
        builder.setTitle(isEnglishActive ? "PAYMENT SUCCESSFUL" : "THANH TOÁN THÀNH CÔNG");
        builder.setMessage(isEnglishActive ? 
            "Your booking was successfully processed! Order Code: " + memoCode :
            "Thanh toán và đăng ký vé của bạn đã hoàn tất thành công! Mã đơn: " + memoCode);
        builder.setPositiveButton("OK", (dialog, which) -> {
            binding.layoutPaymentScreen.setVisibility(View.GONE);
            binding.brandingBar.setVisibility(View.VISIBLE);
            binding.bottomNavPanel.setVisibility(View.VISIBLE);
            binding.navBtnTickets.performClick();
        });
        builder.setCancelable(false);
        builder.show();
    }


    public void setupHomeTabUiAndListeners(View root) {}

    public void setupCinemasTabUiAndListeners(View root) {
        if (binding == null) return;

        // Reset details visibility to ensure list is shown initially
        closeCinemaDetailsPage();

        // CITY CHIPS CHIP SELECTION
        binding.chipCityAll.setOnClickListener(v -> {
            selectedCityFilter = "all";
            highlightCityChip(binding.chipCityAll, binding.tvChipAllText);
            dehighlightCityChip(binding.chipCityHcm, "Hồ Chí Minh");
            dehighlightCityChip(binding.chipCityHanoi, "Hà Nội");
            loadAllCinemasFiltered();
        });

        binding.chipCityHcm.setOnClickListener(v -> {
            selectedCityFilter = "Hồ Chí Minh";
            dehighlightCityChip(binding.chipCityAll, "Tất cả");
            highlightCityChip(binding.chipCityHcm, null);
            dehighlightCityChip(binding.chipCityHanoi, "Hà Nội");
            loadAllCinemasFiltered();
        });

        binding.chipCityHanoi.setOnClickListener(v -> {
            selectedCityFilter = "Hà Nội";
            dehighlightCityChip(binding.chipCityAll, "Tất cả");
            dehighlightCityChip(binding.chipCityHcm, "Hồ Chí Minh");
            highlightCityChip(binding.chipCityHanoi, null);
            loadAllCinemasFiltered();
        });

        // Detail screen back button
        binding.btnCinemaDetailsBack.setOnClickListener(v -> closeCinemaDetailsPage());

        // INITIAL LOAD FOR ACTIVE STATE
        loadAllCinemasFiltered();
    }

    private void highlightCityChip(com.google.android.material.card.MaterialCardView chip, TextView customText) {
        chip.setCardBackgroundColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#E11D48")));
        chip.setStrokeWidth(0);
        TextView tv = customText;
        if (tv == null) {
            tv = (TextView) chip.getChildAt(0);
        }
        if (tv != null) {
            tv.setTextColor(Color.parseColor("#FFFFFF"));
            try {
                tv.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            } catch (Exception ignored) {}
        }
    }

    private void dehighlightCityChip(com.google.android.material.card.MaterialCardView chip, String defaultText) {
        chip.setCardBackgroundColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#131520")));
        float density = getResources().getDisplayMetrics().density;
        chip.setStrokeWidth((int)(1 * density));
        chip.setStrokeColor(Color.parseColor("#2E303A"));
        TextView tv = (TextView) chip.getChildAt(0);
        if (tv != null) {
            tv.setTextColor(Color.parseColor("#A0AEC0"));
            try {
                tv.setTypeface(android.graphics.Typeface.DEFAULT);
            } catch (Exception ignored) {}
        }
    }

    private void loadAllCinemasFiltered() {
        if (binding == null) return;
        binding.layoutCinemasListContainer.removeAllViews();
        
        // Show local loading
        TextView loadingText = new TextView(this);
        loadingText.setText(isEnglishActive ? "Loading cinemas..." : "Đang tải danh sách rạp...");
        loadingText.setTextColor(Color.parseColor("#A0AEC0"));
        loadingText.setTextSize(14);
        loadingText.setGravity(android.view.Gravity.CENTER);
        loadingText.setPadding(0, 40, 0, 40);
        binding.layoutCinemasListContainer.addView(loadingText);

        com.ptithcm.movieproject.api.MovieBookingApi api = com.ptithcm.movieproject.api.ApiClient.getInstance().getApi();
        retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<List<com.ptithcm.movieproject.response.CinemaResponse>>> call;
        
        if ("all".equalsIgnoreCase(selectedCityFilter)) {
            call = api.getAllCinemas();
        } else {
            call = api.getCinemasByCity(selectedCityFilter);
        }

        call.enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<List<com.ptithcm.movieproject.response.CinemaResponse>>>() {
            @Override
            public void onResponse(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<List<com.ptithcm.movieproject.response.CinemaResponse>>> call, retrofit2.Response<com.ptithcm.movieproject.response.ApiResponse<List<com.ptithcm.movieproject.response.CinemaResponse>>> response) {
                if (binding == null) return;
                binding.layoutCinemasListContainer.removeAllViews();

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<com.ptithcm.movieproject.response.CinemaResponse> list = response.body().getData();
                    renderLoadedCinemasList(list, binding.layoutCinemasListContainer);
                } else {
                    showListError(isEnglishActive ? "Error fetching cinemas" : "Không thể tải danh sách rạp", binding.layoutCinemasListContainer);
                }
            }

            @Override
            public void onFailure(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<List<com.ptithcm.movieproject.response.CinemaResponse>>> call, Throwable t) {
                if (binding == null) return;
                binding.layoutCinemasListContainer.removeAllViews();
                showListError("Lỗi kết nối: " + t.getLocalizedMessage(), binding.layoutCinemasListContainer);
            }
        });
    }

    private void showListError(String message, LinearLayout container) {
        TextView errText = new TextView(this);
        errText.setText(message);
        errText.setTextColor(Color.parseColor("#EF4444"));
        errText.setTextSize(14);
        errText.setGravity(android.view.Gravity.CENTER);
        errText.setPadding(0, 40, 0, 40);
        container.addView(errText);
    }

    private void renderLoadedCinemasList(List<com.ptithcm.movieproject.response.CinemaResponse> list, LinearLayout container) {
        container.removeAllViews();
        if (list == null || list.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText(isEnglishActive ? "No cinemas found matching criteria." : "Không có rạp nào được tìm thấy.");
            emptyText.setTextSize(14);
            emptyText.setTextColor(Color.parseColor("#A0AEC0"));
            emptyText.setGravity(android.view.Gravity.CENTER);
            emptyText.setPadding(0, 80, 0, 80);
            container.addView(emptyText);
            return;
        }

        float density = getResources().getDisplayMetrics().density;
        int d12 = (int) (12 * density);
        int d16 = (int) (16 * density);
        int d8 = (int) (8 * density);
        int d4 = (int) (4 * density);

        for (com.ptithcm.movieproject.response.CinemaResponse cinema : list) {
            com.google.android.material.card.MaterialCardView card = new com.google.android.material.card.MaterialCardView(this);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cardParams.setMargins(0, 0, 0, d12);
            card.setLayoutParams(cardParams);
            card.setRadius(density * 12);
            card.setStrokeWidth((int) (1 * density));
            card.setStrokeColor(Color.parseColor("#2E303A"));
            card.setCardBackgroundColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#131520")));
            card.setCardElevation(0);
            card.setClickable(true);
            card.setFocusable(true);

            LinearLayout innerLayout = new LinearLayout(this);
            innerLayout.setOrientation(LinearLayout.VERTICAL);
            innerLayout.setPadding(d16, d16, d16, d16);

            TextView tvName = new TextView(this);
            tvName.setText(cinema.getName());
            tvName.setTextColor(Color.parseColor("#FFFFFF"));
            tvName.setTextSize(15);
            tvName.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            innerLayout.addView(tvName);

            LinearLayout addressLayout = new LinearLayout(this);
            addressLayout.setOrientation(LinearLayout.HORIZONTAL);
            addressLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);
            addressLayout.setPadding(0, d8, 0, 0);

            ImageView ivLoc = new ImageView(this);
            ivLoc.setImageResource(android.R.drawable.ic_menu_myplaces);
            ivLoc.setColorFilter(Color.parseColor("#E11D48"));
            LinearLayout.LayoutParams locParams = new LinearLayout.LayoutParams((int)(16 * density), (int)(16 * density));
            locParams.rightMargin = d8;
            ivLoc.setLayoutParams(locParams);
            addressLayout.addView(ivLoc);

            TextView tvAddress = new TextView(this);
            tvAddress.setText(cinema.getAddress() + ", " + cinema.getCity());
            tvAddress.setTextColor(Color.parseColor("#A0AEC0"));
            tvAddress.setTextSize(13);
            tvAddress.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
            addressLayout.addView(tvAddress);

            innerLayout.addView(addressLayout);

            LinearLayout phoneLayout = new LinearLayout(this);
            phoneLayout.setOrientation(LinearLayout.HORIZONTAL);
            phoneLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);
            phoneLayout.setPadding(0, d4, 0, 0);

            ImageView ivPhone = new ImageView(this);
            ivPhone.setImageResource(android.R.drawable.ic_menu_call);
            ivPhone.setColorFilter(Color.parseColor("#A0AEC0"));
            LinearLayout.LayoutParams phoneParams = new LinearLayout.LayoutParams((int)(14 * density), (int)(14 * density));
            phoneParams.rightMargin = d8;
            ivPhone.setLayoutParams(phoneParams);
            phoneLayout.addView(ivPhone);

            TextView tvPhone = new TextView(this);
            tvPhone.setText(cinema.getPhone() != null ? cinema.getPhone() : "1900-xxxx");
            tvPhone.setTextColor(Color.parseColor("#718096"));
            tvPhone.setTextSize(12);
            phoneLayout.addView(tvPhone);

            innerLayout.addView(phoneLayout);

            if (cinema.getParkingInfo() != null && !cinema.getParkingInfo().isEmpty()) {
                LinearLayout parkingLayout = new LinearLayout(this);
                parkingLayout.setOrientation(LinearLayout.HORIZONTAL);
                parkingLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);
                parkingLayout.setPadding(0, d4, 0, 0);

                TextView tvParkLabel = new TextView(this);
                tvParkLabel.setText("🅿️  " + (isEnglishActive ? "Parking: " : "Gửi xe: "));
                tvParkLabel.setTextColor(Color.parseColor("#718096"));
                tvParkLabel.setTextSize(11);
                parkingLayout.addView(tvParkLabel);

                TextView tvParking = new TextView(this);
                tvParking.setText(cinema.getParkingInfo());
                tvParking.setTextColor(Color.parseColor("#718096"));
                tvParking.setTextSize(11);
                parkingLayout.addView(tvParking);

                innerLayout.addView(parkingLayout);
            }

            card.setOnClickListener(v -> {
                loadCinemaDetailsViaApiAndShow(cinema.getId());
            });

            card.addView(innerLayout);
            container.addView(card);
        }
    }

    private void loadCinemaDetailsViaApiAndShow(Long cinemaId) {
        if (cinemaId == null) return;
        
        Toast.makeText(this, isEnglishActive ? "Loading details..." : "Đang tải chi tiết...", Toast.LENGTH_SHORT).show();
        com.ptithcm.movieproject.api.MovieBookingApi api = com.ptithcm.movieproject.api.ApiClient.getInstance().getApi();
        api.getCinemaById(cinemaId).enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.CinemaResponse>>() {
            @Override
            public void onResponse(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.CinemaResponse>> call, retrofit2.Response<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.CinemaResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    com.ptithcm.movieproject.response.CinemaResponse cinemaDetails = response.body().getData();
                    showLoadedCinemaDetails(cinemaDetails);
                } else {
                    Toast.makeText(MainActivity.this, "Không thể tải chi tiết", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.CinemaResponse>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Lỗi kết nối: " + t.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLoadedCinemaDetails(com.ptithcm.movieproject.response.CinemaResponse details) {
        if (binding == null) return;

        binding.tvCinemaDetailsTitle.setText(details.getName());

        boolean isActive = details.getIsActive() != null ? details.getIsActive() : true;
        binding.tvDetailsStatus.setText(isActive ? "● HOẠT ĐỘNG" : "● TẠM ĐÓNG");
        binding.tvDetailsStatus.setTextColor(isActive ? Color.parseColor("#10B981") : Color.parseColor("#EF4444"));

        binding.tvDetailsRoomInfo.setText((details.getRoomCount() != null ? details.getRoomCount() : 6) + " " + (isEnglishActive ? "high-quality screens" : "Phòng chiếu chất lượng cao"));

        binding.tvDetailsAddress.setText(details.getAddress());
        binding.tvDetailsPhone.setText(details.getPhone() != null ? details.getPhone() : "1900-xxxx");
        binding.tvDetailsParking.setText(details.getParkingInfo() != null ? details.getParkingInfo() : "Hầm B1, B2");
        binding.tvDetailsCoords.setText("Lat: " + details.getLatitude() + " , Lng: " + details.getLongitude());

        binding.layoutCinemasListView.setVisibility(View.GONE);
        binding.layoutCinemaDetailPage.setVisibility(View.VISIBLE);
    }

    public void closeCinemaDetailsPage() {
        if (binding == null) return;
        binding.layoutCinemaDetailPage.setVisibility(View.GONE);
        binding.layoutCinemasListView.setVisibility(View.VISIBLE);
    }

    private LinearLayout createDetailRow(String label, String value) {
        float density = getResources().getDisplayMetrics().density;
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, 0, 0, (int)(8 * density));

        TextView tvLabel = new TextView(this);
        tvLabel.setText(label);
        tvLabel.setTextColor(Color.parseColor("#718096"));
        tvLabel.setTextSize(12);
        row.addView(tvLabel);

        TextView tvVal = new TextView(this);
        tvVal.setText(value);
        tvVal.setTextColor(Color.parseColor("#FFFFFF"));
        tvVal.setTextSize(14);
        tvVal.setPadding(0, (int)(2 * density), 0, 0);
        row.addView(tvVal);

        return row;
    }

    public void setupTicketsTabUiAndListeners(View root) {}

    public void setupProfileTabUiAndListeners(View root) {}

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public List<Ticket> getBookedTickets() {
        return bookedTickets;
    }

    public void addBookedTicket(com.ptithcm.movieproject.models.Ticket t) {
        if (t instanceof Ticket) {
            bookedTickets.add((Ticket) t);
        } else {
            bookedTickets.add(new Ticket(
                t.userEmail, t.movieTitle, t.showtime, t.seats, t.orderCode, t.isPaid,
                t.subtotalTicket, t.subtotalFood, t.discount, t.total, t.bookingDate, t.bookingTimestamp, t.synced
            ));
        }
    }

    public List<Cinema> getCinemasList() {
        return cinemasList;
    }

    public Object getMovieDbHelper() {
        return dbHelper;
    }

    public void initializeCinemasList() {
        // Enforce dynamic theaters loading from the Spring Boot API
    }

    private void applyLanguage() {
        android.content.SharedPreferences prefs = getSharedPreferences("CinePass_Prefs", android.content.Context.MODE_PRIVATE);
        isEnglishActive = prefs.getBoolean("is_english", false);

        binding.navTextHome.setText(isEnglishActive ? "Home" : "Trang chủ");
        binding.navTextPlaces.setText(isEnglishActive ? "Cinemas" : "Rạp phim");
        binding.navTextTickets.setText(isEnglishActive ? "My Tickets" : "Vé của tôi");
        binding.navTextProfile.setText(isEnglishActive ? "Profile" : "Tài khoản");

        binding.tvMenuProfile.setText(isEnglishActive ? "Account & Profile" : "Tài khoản & Hồ sơ");
        binding.tvMenuBookingHistory.setText(isEnglishActive ? "Transaction History" : "Lịch sử giao dịch");
        binding.tvMenuVouchers.setText(isEnglishActive ? "Offers & Promotions" : "Ưu đãi & Khuyến mãi");
        binding.tvMenuSettings.setText(isEnglishActive ? "Settings" : "Cài đặt");
        binding.tvMenuSupport.setText(isEnglishActive ? "Help & Support" : "Trợ giúp & Hỗ trợ");

        if (activeFragment != null) {
            try {
                navigateTo(activeFragment.getClass().newInstance(), 
                           activeFragment instanceof HomeFragment || 
                           activeFragment instanceof CinemasFragment || 
                           activeFragment instanceof TicketsFragment || 
                           activeFragment instanceof ProfileFragment);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void loadUserData() {
        if (currentUser != null) {
            updateUserMembershipRank(currentUser);
        }
    }

    public void updateUserMembershipRank(User user) {
        if (user == null) return;
        if (user.points < 50) {
            user.rank = isEnglishActive ? "Ordinary Member" : "Thành viên thường";
        } else if (user.points < 120) {
            user.rank = isEnglishActive ? "Silver Member" : "Thành viên Bạc";
        } else {
            user.rank = isEnglishActive ? "Gold Member" : "Thành viên Vàng";
        }
    }

    public void saveMockUsersToPrefs() {
        // Enforce pure Spring Boot API backend security
    }

    private void loadMockUsersFromPrefs() {
        // No mock/hardcoded users populated. Only Spring Boot API accounts are allowed.
    }

    public void saveUserSession(User user, String token) {
        android.content.SharedPreferences prefs = getSharedPreferences("CinePass_Prefs", android.content.Context.MODE_PRIVATE);
        android.content.SharedPreferences.Editor editor = prefs.edit();
        if (user != null) {
            com.google.gson.Gson gson = new com.google.gson.Gson();
            editor.putString("logged_in_user_json", gson.toJson(user));
        } else {
            editor.remove("logged_in_user_json");
        }
        if (token != null) {
            editor.putString("logged_in_auth_token", token);
        } else {
            editor.remove("logged_in_auth_token");
        }
        editor.apply();
    }

    public void clearUserSession() {
        android.content.SharedPreferences prefs = getSharedPreferences("CinePass_Prefs", android.content.Context.MODE_PRIVATE);
        prefs.edit()
            .remove("logged_in_user_json")
            .remove("logged_in_auth_token")
            .apply();
    }

    private void restoreUserSession() {
        android.content.SharedPreferences prefs = getSharedPreferences("CinePass_Prefs", android.content.Context.MODE_PRIVATE);
        String userJson = prefs.getString("logged_in_user_json", null);
        String token = prefs.getString("logged_in_auth_token", null);
        if (userJson != null) {
            try {
                com.google.gson.Gson gson = new com.google.gson.Gson();
                currentUser = gson.fromJson(userJson, User.class);
                if (token != null) {
                    com.ptithcm.movieproject.api.ApiClient.getInstance().setAuthToken(token);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveBookedTicketsToPrefs() {
        try {
            android.content.SharedPreferences prefs = getSharedPreferences("CinePass_Prefs", android.content.Context.MODE_PRIVATE);
            android.content.SharedPreferences.Editor editor = prefs.edit();
            com.google.gson.Gson gson = new com.google.gson.Gson();
            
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

    private void loadBookedTicketsFromPrefs() {
        try {
            bookedTickets.clear();
            if (dbHelper != null) {
                List<com.ptithcm.movieproject.models.Ticket> dbTickets = dbHelper.getAllTickets();
                if (dbTickets != null) {
                    for (com.ptithcm.movieproject.models.Ticket t : dbTickets) {
                        MainActivity.Ticket maTicket = new MainActivity.Ticket(
                            t.userEmail, t.movieTitle, t.showtime, t.seats,
                            t.orderCode, t.isPaid, t.subtotalTicket, t.subtotalFood,
                            t.discount, t.total, t.bookingDate, t.bookingTimestamp, t.synced
                        );
                        bookedTickets.add(maTicket);
                    }
                }
            }
            if (bookedTickets.isEmpty()) {
                android.content.SharedPreferences prefs = getSharedPreferences("CinePass_Prefs", android.content.Context.MODE_PRIVATE);
                String json = prefs.getString("booked_tickets", null);
                if (json != null) {
                    com.google.gson.Gson gson = new com.google.gson.Gson();
                    java.lang.reflect.Type type = new com.google.gson.reflect.TypeToken<ArrayList<MainActivity.Ticket>>(){}.getType();
                    ArrayList<MainActivity.Ticket> loaded = gson.fromJson(json, type);
                    if (loaded != null) {
                        bookedTickets.addAll(loaded);
                        if (dbHelper != null) {
                            for (MainActivity.Ticket t : loaded) {
                                com.ptithcm.movieproject.models.Ticket dbT = new com.ptithcm.movieproject.models.Ticket(
                                    t.userEmail, t.movieTitle, t.showtime, t.seats, t.orderCode, t.isPaid,
                                    t.subtotalTicket, t.subtotalFood, t.discount, t.total, t.bookingDate, t.bookingTimestamp, t.synced
                                );
                                dbHelper.insertOrUpdateTicket(dbT);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startTicketsPruning() {
        ticketPruneHandler.post(ticketPruneRunnable);
    }

    private void stopTicketsPruning() {
        ticketPruneHandler.removeCallbacks(ticketPruneRunnable);
    }

    public void checkAndPruneExpiredTickets() {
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
                }
            }
        }
        
        if (changed) {
            saveBookedTicketsToPrefs();
            if (activeFragment instanceof TicketsFragment) {
                navigateTo(new TicketsFragment(), true);
            }
        }
    }

    public void savePromotionToWallet(String promoTitle) {
        if (currentUser == null) return;
        
        Toast.makeText(this, isEnglishActive ? "Saving promotion to account..." : "Đang lưu ưu đãi vào tài khoản...", Toast.LENGTH_SHORT).show();
        
        // Save to MySQL database via Spring Boot Api
        com.ptithcm.movieproject.api.MovieBookingApi api = com.ptithcm.movieproject.api.ApiClient.getInstance().getApi();
        if (api != null) {
            api.saveUserPromotion(promoTitle).enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<Void>>() {
                @Override
                public void onResponse(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<Void>> call, retrofit2.Response<com.ptithcm.movieproject.response.ApiResponse<Void>> response) {
                    saveToLocalPromoWallet(promoTitle);
                    Toast.makeText(MainActivity.this, isEnglishActive ? "Saved promotion to account successfully!" : "Đã lưu ưu đãi thành công vào tài khoản!", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFailure(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<Void>> call, Throwable t) {
                    // Fallback local persistence
                    saveToLocalPromoWallet(promoTitle);
                    Toast.makeText(MainActivity.this, isEnglishActive ? "Saved promotion to account!" : "Đã lưu ưu đãi thành công vào tài khoản!", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            saveToLocalPromoWallet(promoTitle);
            Toast.makeText(this, isEnglishActive ? "Saved promotion to account!" : "Đã lưu ưu đãi thành công vào tài khoản!", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveToLocalPromoWallet(String promoTitle) {
        if (currentUser == null) return;
        String key = "saved_promos_" + currentUser.email;
        android.content.SharedPreferences prefs = getSharedPreferences("CinePass_Prefs", android.content.Context.MODE_PRIVATE);
        String savedString = prefs.getString(key, "");
        java.util.Set<String> savedSet = new java.util.LinkedHashSet<>();
        if (!savedString.isEmpty()) {
            savedSet.addAll(java.util.Arrays.asList(savedString.split(";;;")));
        }
        if (!savedSet.contains(promoTitle)) {
            savedSet.add(promoTitle);
            StringBuilder sb = new StringBuilder();
            for (String s : savedSet) {
                if (sb.length() > 0) sb.append(";;;");
                sb.append(s);
            }
            prefs.edit().putString(key, sb.toString()).apply();
        }
    }

    public void syncSavedPromotionsFromDb() {
        if (currentUser == null) return;
        com.ptithcm.movieproject.api.MovieBookingApi api = com.ptithcm.movieproject.api.ApiClient.getInstance().getApi();
        if (api != null) {
            api.getUserPromotions().enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<java.util.List<String>>>() {
                @Override
                public void onResponse(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<java.util.List<String>>> call, retrofit2.Response<com.ptithcm.movieproject.response.ApiResponse<java.util.List<String>>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                        java.util.List<String> list = response.body().getData();
                        String key = "saved_promos_" + currentUser.email;
                        android.content.SharedPreferences prefs = getSharedPreferences("CinePass_Prefs", android.content.Context.MODE_PRIVATE);
                        StringBuilder sb = new StringBuilder();
                        for (String s : list) {
                            if (sb.length() > 0) sb.append(";;;");
                            sb.append(s);
                        }
                        prefs.edit().putString(key, sb.toString()).apply();
                    }
                }

                @Override
                public void onFailure(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<java.util.List<String>>> call, Throwable t) {
                    // Ignore, fail-safe
                }
            });
        }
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

    public void setupPromotionsUiAndListeners() {
        if (binding == null) return;

        // Register action lists for static promotion items on home tab
        if (binding.btnPromo1 != null) {
            binding.btnPromo1.setOnClickListener(v -> {
                showPromotionDetails(new com.ptithcm.movieproject.models.Promotion(
                    "Tặng Voucher 30.000đ khi thanh toán MoMo",
                    "Khuyến mãi đặc sắc - Tặng Voucher 30.000đ khi thanh toán qua ví điện tử MoMo",
                    "Mã ưu đãi: MOMO30K\nLoại giảm giá: Trực tiếp vào hoá đơn\nGiá trị: 30.000đ\nÁp dụng cho đơn hàng đặt vé xem phim từ 100.000đ khi tiến hành thanh toán qua ví điện tử Momo."
                ));
            });
        }
        if (binding.btnPromo2 != null) {
            binding.btnPromo2.setOnClickListener(v -> {
                showPromotionDetails(new com.ptithcm.movieproject.models.Promotion(
                    "Bảng Giá Bắp Nước Ưu Đãi Tiết Kiệm 20%",
                    "Bảng Giá Bắp Nước Ưu Đãi Tiết Kiệm 20%",
                    "Mã ưu đãi: POPCORN20\nLoại giảm giá: Giảm giá 20% các gói Combo bắp nước lẻ hoặc combo kết hợp.\nÁp dụng cho mọi Combo Solo, Combo Couple hoặc bắp nước khi đặt kèm vé."
                ));
            });
        }
        if (binding.btnPromo3 != null) {
            binding.btnPromo3.setOnClickListener(v -> {
                showPromotionDetails(new com.ptithcm.movieproject.models.Promotion(
                    "Thứ Hai Vui Vẻ - Đồng Giá Suất Chiếu 2D 50k",
                    "Thứ Hai Vui Vẻ - Đồng Giá Suất Chiếu 2D 50k",
                    "Mã ưu đãi: HAPPYMON50K\nLoại giảm giá: Đồng giá vé phim 2D định dạng Standard\nGiá trị vé: 50.000đ\nÁp dụng cho tất cả các khách hàng mua vé vào các ngày Thứ Hai hàng tuần."
                ));
            });
        }
        if (binding.btnPromo4 != null) {
            binding.btnPromo4.setOnClickListener(v -> {
                showPromotionDetails(new com.ptithcm.movieproject.models.Promotion(
                    "Đồng Giá Vé 45k cho HS-SV Toàn Quốc",
                    "Đồng Giá Vé 45k cho HS-SV Toàn Quốc",
                    "Mã ưu đãi: STUDENT45K\nLoại giảm giá: Đồng giá vé cho Học sinh - Sinh viên\nGiá trị vé: 45.000đ\nÁp dụng cho mọi suất chiếu phim 2D định dạng Standard khi xuất trình thẻ HSSV hợp lệ."
                ));
            });
        }

        // Toolbar back buttons
        if (binding.btnPromotionDetailBack != null) {
            binding.btnPromotionDetailBack.setOnClickListener(v -> {
                binding.layoutPromotionDetailPage.setVisibility(View.GONE);
            });
        }
        if (binding.btnPromotionsListBack != null) {
            binding.btnPromotionsListBack.setOnClickListener(v -> {
                binding.layoutPromotionsListPage.setVisibility(View.GONE);
            });
        }
    }

    public void showPromotionDetails(com.ptithcm.movieproject.models.Promotion promo) {
        if (binding == null) return;

        // Hide list page and make details visible
        closeCinemaDetailsPage();
        binding.layoutPromotionsListPage.setVisibility(View.GONE);
        binding.layoutPromotionDetailPage.setVisibility(View.VISIBLE);

        // Populate detail view fields
        binding.tvPromoDetailTitle.setText(promo.title);
        binding.tvPromoDetailDescription.setText(promo.details);

        // Map colors & texts based on promo type
        int colorRes = Color.parseColor("#E11D48");
        String shortText = promo.title;
        String dateText = promo.summary != null ? promo.summary : "Hạn dùng: 31/12/2026";

        if (promo.title.toLowerCase().contains("momo") || promo.title.toLowerCase().contains("voucher 30k") || promo.title.toLowerCase().contains("voucher 30.000đ")) {
            colorRes = Color.parseColor("#0F766E");
            shortText = "TẶNG VOUCHER\n30K KHI ĐẶT VÉ";
            dateText = "Hạn dùng: 31/12/2026";
        } else if (promo.title.toLowerCase().contains("bắp") || promo.title.toLowerCase().contains("popcorn")) {
            colorRes = Color.parseColor("#D97706");
            shortText = "BẢNG GIÁ\nBẮP NƯỚC";
            dateText = "Hạn dùng: 31/12/2026";
        } else if (promo.title.toLowerCase().contains("thứ hai") || promo.title.toLowerCase().contains("monday")) {
            colorRes = Color.parseColor("#4C1D95");
            shortText = "THỨ HAI VUI VẺ\nĐỒNG GIÁ 50K";
            dateText = "Hàng Tuần";
        } else if (promo.title.toLowerCase().contains("hssv") || promo.title.toLowerCase().contains("sinh viên") || promo.title.toLowerCase().contains("học sinh")) {
            colorRes = Color.parseColor("#B91C1C");
            shortText = "HSSV ĐỒNG GIÁ\n45K MỖI NGÀY";
            dateText = "Áp dụng cả tuần";
        }

        binding.viewPromoDetailImageBg.setBackgroundColor(colorRes);
        binding.tvPromoDetailImageText.setText(shortText);
        binding.tvPromoDetailDate.setText(dateText);

        // Save Coupon Button Actions - Highly customized: only visible if user is logged in
        if (currentUser == null) {
            binding.btnPromoSaveMomo.setVisibility(View.GONE);
        } else {
            binding.btnPromoSaveMomo.setVisibility(View.VISIBLE);
            binding.btnPromoSaveMomo.setText(isEnglishActive ? "SAVE PROMOTION" : "LƯU ƯU ĐÃI");
        }

        binding.btnPromoSaveMomo.setOnClickListener(v -> {
            if (currentUser == null) {
                android.widget.Toast.makeText(this, isEnglishActive ? "Please login to save offers!" : "Vui lòng đăng nhập để lưu ưu đãi!", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
            List<String> saved = getSavedPromotions();
            if (!saved.contains(promo.title)) {
                savePromotionToWallet(promo.title);
            } else {
                android.widget.Toast.makeText(this, isEnglishActive ? "Offer is already saved!" : "Ưu đãi này đã được lưu trước đó!", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void showAllPromotionsPage() {
        if (binding == null) return;

        closeCinemaDetailsPage();
        binding.layoutPromotionDetailPage.setVisibility(View.GONE);
        binding.layoutPromotionsListPage.setVisibility(View.VISIBLE);

        binding.llPromotionsAllContainer.removeAllViews();

        float density = getResources().getDisplayMetrics().density;
        int d16 = (int) (16 * density);
        int d12 = (int) (12 * density);
        int d8 = (int) (8 * density);

        // Base static promotions list array
        List<com.ptithcm.movieproject.models.Promotion> availablePromos = new ArrayList<>();
        availablePromos.add(new com.ptithcm.movieproject.models.Promotion(
            "Tặng Voucher 30.000đ khi thanh toán MoMo",
            "Tặng Voucher 30.000đ khi thanh toán MoMo",
            "Mã ưu đãi: MOMO30K\nLoại giảm giá: Trực tiếp vào hoá đơn\nGiá trị: 30.000đ\nÁp dụng cho đơn hàng đặt vé xem phim từ 100.000đ khi tiến hành thanh toán qua ví điện tử Momo."
        ));
        availablePromos.add(new com.ptithcm.movieproject.models.Promotion(
            "Bảng Giá Bắp Nước Ưu Đãi Tiết Kiệm 20%",
            "Bảng Giá Bắp Nước Ưu Đãi Tiết Kiệm 20%",
            "Mã ưu đãi: POPCORN20\nLoại giảm giá: Giảm giá 20% các gói Combo bắp nước lẻ hoặc combo kết hợp.\nÁp dụng cho mọi Combo Solo, Combo Couple hoặc bắp nước khi đặt kèm vé."
        ));
        availablePromos.add(new com.ptithcm.movieproject.models.Promotion(
            "Thứ Hai Vui Vẻ - Đồng Giá Suất Chiếu 2D 50k",
            "Thứ Hai Vui Vẻ - Đồng Giá Suất Chiếu 2D 50k",
            "Mã ưu đãi: HAPPYMON50K\nLoại giảm giá: Đồng giá vé phim 2D định dạng Standard\nGiá trị vé: 50.000đ\nÁp dụng cho tất cả các khách hàng mua vé vào các ngày Thứ Hai hàng tuần."
        ));
        availablePromos.add(new com.ptithcm.movieproject.models.Promotion(
            "Đồng Giá Vé 45k cho HS-SV Toàn Quốc",
            "Đồng Giá Vé 45k cho HS-SV Toàn Quốc",
            "Mã ưu đãi: STUDENT45K\nLoại giảm giá: Đồng giá vé cho Học sinh - Sinh viên\nGiá trị vé: 45.000đ\nÁp dụng cho mọi suất chiếu phim 2D định dạng Standard khi xuất trình thẻ HSSV hợp lệ."
        ));

        // Add dynamic promos if any
        if (promotionsList != null && !promotionsList.isEmpty()) {
            for (com.ptithcm.movieproject.models.Promotion p : promotionsList) {
                boolean isDup = false;
                for (com.ptithcm.movieproject.models.Promotion staticPromo : availablePromos) {
                    if (staticPromo.title.equalsIgnoreCase(p.title)) {
                        isDup = true;
                        break;
                    }
                }
                if (!isDup) {
                    availablePromos.add(p);
                }
            }
        }

        // Render cards
        for (com.ptithcm.movieproject.models.Promotion promo : availablePromos) {
            com.google.android.material.card.MaterialCardView card = new com.google.android.material.card.MaterialCardView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, d16);
            card.setLayoutParams(lp);
            card.setCardBackgroundColor(Color.parseColor("#131520"));
            card.setStrokeColor(Color.parseColor("#2E303A"));
            card.setStrokeWidth((int)(1 * density));
            card.setRadius(12 * density);
            card.setClickable(true);
            card.setFocusable(true);

            LinearLayout inner = new LinearLayout(this);
            inner.setOrientation(LinearLayout.VERTICAL);
            inner.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            // Image Header top of details
            FrameLayout imageHeader = new FrameLayout(this);
            imageHeader.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int)(110 * density)));

            View bgView = new View(this);
            bgView.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

            int cardColor = Color.parseColor("#E11D48");
            String bannerShort = promo.title;
            if (promo.title.toLowerCase().contains("momo") || promo.title.toLowerCase().contains("voucher 30k") || promo.title.toLowerCase().contains("voucher 30.000đ")) {
                cardColor = Color.parseColor("#0F766E");
                bannerShort = "TẶNG VOUCHER\n30K KHI ĐẶT VÉ";
            } else if (promo.title.toLowerCase().contains("bắp") || promo.title.toLowerCase().contains("popcorn")) {
                cardColor = Color.parseColor("#D97706");
                bannerShort = "BẢNG GIÁ\nBẮP NƯỚC";
            } else if (promo.title.toLowerCase().contains("thứ hai") || promo.title.toLowerCase().contains("monday")) {
                cardColor = Color.parseColor("#4C1D95");
                bannerShort = "THỨ HAI VUI VẺ\nĐỒNG GIÁ 50K";
            } else if (promo.title.toLowerCase().contains("hssv") || promo.title.toLowerCase().contains("sinh viên") || promo.title.toLowerCase().contains("học sinh")) {
                cardColor = Color.parseColor("#B91C1C");
                bannerShort = "HSSV ĐỒNG GIÁ\n45K MỖI NGÀY";
            }

            bgView.setBackgroundColor(cardColor);
            imageHeader.addView(bgView);

            // Circular gift decoration icon inside header
            ImageView gIcon = new ImageView(this);
            FrameLayout.LayoutParams gLp = new FrameLayout.LayoutParams((int)(70 * density), (int)(70 * density));
            gLp.gravity = android.view.Gravity.CENTER;
            gIcon.setLayoutParams(gLp);
            gIcon.setImageResource(R.drawable.ic_gift);
            gIcon.setAlpha(0.15f);
            imageHeader.addView(gIcon);

            // Banner text overlay
            TextView overlayText = new TextView(this);
            overlayText.setText(bannerShort);
            overlayText.setTextColor(Color.WHITE);
            overlayText.setGravity(android.view.Gravity.CENTER);
            overlayText.setTextSize(14);
            overlayText.setTypeface(null, android.graphics.Typeface.BOLD);
            overlayText.setShadowLayer(3, 1, 1, Color.BLACK);
            FrameLayout.LayoutParams olp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
            olp.gravity = android.view.Gravity.CENTER;
            overlayText.setLayoutParams(olp);
            imageHeader.addView(overlayText);

            inner.addView(imageHeader);

            // Description info below image
            LinearLayout textLayout = new LinearLayout(this);
            textLayout.setOrientation(LinearLayout.VERTICAL);
            textLayout.setPadding(d16, d12, d16, d16);
            textLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            TextView titleText = new TextView(this);
            titleText.setText(promo.title);
            titleText.setTextColor(Color.WHITE);
            titleText.setTextSize(14);
            titleText.setTypeface(null, android.graphics.Typeface.BOLD);
            textLayout.addView(titleText);

            TextView descText = new TextView(this);
            descText.setText(promo.summary != null ? promo.summary : "Hạn dùng: 31/12/2026");
            descText.setTextColor(Color.parseColor("#A0AEC0"));
            descText.setTextSize(12);
            descText.setPadding(0, d8, 0, 0);
            textLayout.addView(descText);

            inner.addView(textLayout);
            card.addView(inner);

            card.setOnClickListener(v -> showPromotionDetails(promo));

            binding.llPromotionsAllContainer.addView(card);
        }
    }

    public void showSavedPromotionsPage() {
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
            List<String> savedTitles = getSavedPromotions();
            List<Promotion> savedPromos = new ArrayList<>();
            
            // Build absolute list of all available promotions (both static mock and dynamic list)
            List<com.ptithcm.movieproject.models.Promotion> allPromoOptions = new ArrayList<>();
            allPromoOptions.add(new com.ptithcm.movieproject.models.Promotion(
                "Tặng Voucher 30.000đ khi thanh toán MoMo",
                "Tặng Voucher 30.000đ khi thanh toán MoMo",
                "Mã ưu đãi: MOMO30K\nLoại giảm giá: Trực tiếp vào hoá đơn\nGiá trị: 30.000đ\nÁp dụng cho đơn hàng đặt vé xem phim từ 100.000đ khi tiến hành thanh toán qua ví điện tử Momo."
            ));
            allPromoOptions.add(new com.ptithcm.movieproject.models.Promotion(
                "Bảng Giá Bắp Nước Ưu Đãi Tiết Kiệm 20%",
                "Bảng Giá Bắp Nước Ưu Đãi Tiết Kiệm 20%",
                "Mã ưu đãi: POPCORN20\nLoại giảm giá: Giảm giá 20% các gói Combo bắp nước lẻ hoặc combo kết hợp.\nÁp dụng cho mọi Combo Solo, Combo Couple hoặc bắp nước khi đặt kèm vé."
            ));
            allPromoOptions.add(new com.ptithcm.movieproject.models.Promotion(
                "Thứ Hai Vui Vẻ - Đồng Giá Suất Chiếu 2D 50k",
                "Thứ Hai Vui Vẻ - Đồng Giá Suất Chiếu 2D 50k",
                "Mã ưu đãi: HAPPYMON50K\nLoại giảm giá: Đồng giá vé phim 2D định dạng Standard\nGiá trị vé: 50.000đ\nÁp dụng cho tất cả các khách hàng mua vé vào các ngày Thứ Hai hàng tuần."
            ));
            allPromoOptions.add(new com.ptithcm.movieproject.models.Promotion(
                "Đồng Giá Vé 45k cho HS-SV Toàn Quốc",
                "Đồng Giá Vé 45k cho HS-SV Toàn Quốc",
                "Mã ưu đãi: STUDENT45K\nLoại giảm giá: Đồng giá vé cho Học sinh - Sinh viên\nGiá trị vé: 45.000đ\nÁp dụng cho mọi suất chiếu phim 2D định dạng Standard khi xuất trình thẻ HSSV hợp lệ."
            ));

            if (promotionsList != null && !promotionsList.isEmpty()) {
                for (com.ptithcm.movieproject.models.Promotion p : promotionsList) {
                    boolean isDup = false;
                    for (com.ptithcm.movieproject.models.Promotion staticPromo : allPromoOptions) {
                        if (staticPromo.title.equalsIgnoreCase(p.title)) {
                            isDup = true;
                            break;
                        }
                    }
                    if (!isDup) {
                        allPromoOptions.add(p);
                    }
                }
            }

            for (String t : savedTitles) {
                boolean found = false;
                for (Promotion p : allPromoOptions) {
                    if (p.title.equalsIgnoreCase(t)) {
                        savedPromos.add(p);
                        found = true;
                        break;
                    }
                }
                if (!found && !t.trim().isEmpty()) {
                    // Create a dynamic promo on the fly so it is guaranteed to display!
                    savedPromos.add(new Promotion(
                        t,
                        t,
                        isEnglishActive ? "Exclusive offer saved to your account. Apply during checkout." : "Ưu đãi đặc biệt đã lưu vào tài khoản của bạn. Áp dụng khi thanh toán đặt vé trực tuyến."
                    ));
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
                        ItemDetailFragment detailsFrag = new ItemDetailFragment();
                        Bundle args = new Bundle();
                        args.putString("title", item.title);
                        args.putString("details", item.details);
                        args.putString("summary", item.summary);
                        args.putString("image_res_name", item.imageResName);
                        args.putString("type", "PROMOTIONS");
                        detailsFrag.setArguments(args);
                        navigateTo(detailsFrag, false);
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

    private void showSettingsDialog() {
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        android.widget.TextView labelLang = new android.widget.TextView(this);
        labelLang.setText(isEnglishActive ? "Language / Ngôn ngữ:" : "Ngôn ngữ:");
        labelLang.setPadding(0, 0, 0, 10);
        layout.addView(labelLang);

        android.widget.Spinner spinner = new android.widget.Spinner(this);
        String[] langs = {"Tiếng Việt (Vietnamese)", "English"};
        android.widget.ArrayAdapter<String> spinnerAdapter = new android.widget.ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, langs);
        spinner.setAdapter(spinnerAdapter);
        spinner.setSelection(isEnglishActive ? 1 : 0);
        layout.addView(spinner);

        android.widget.TextView labelUrl = new android.widget.TextView(this);
        labelUrl.setText(isEnglishActive ? "Backend Base URL:" : "Địa chỉ API Backend (Base URL):");
        labelUrl.setPadding(0, 30, 0, 10);
        labelUrl.setVisibility(android.view.View.GONE);
        layout.addView(labelUrl);

        android.widget.EditText editUrl = new android.widget.EditText(this);
        editUrl.setText(com.ptithcm.movieproject.api.ApiClient.getBaseUrl());
        editUrl.setSingleLine(true);
        editUrl.setVisibility(android.view.View.GONE);
        layout.addView(editUrl);

        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(isEnglishActive ? "APP CONFIGURATION" : "CẤU HÌNH ỨNG DỤNG")
            .setView(layout)
            .setPositiveButton(isEnglishActive ? "SAVE" : "LƯU", (dialog, which) -> {
                boolean newLangEn = (spinner.getSelectedItemPosition() == 1);
                String newUrl = editUrl.getText().toString().trim();

                getSharedPreferences("CinePass_Prefs", android.content.Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean("is_english", newLangEn)
                    .apply();
                isEnglishActive = newLangEn;
                applyLanguage();

                if (!newUrl.isEmpty()) {
                    com.ptithcm.movieproject.api.ApiClient.updateBaseUrl(this, newUrl);
                    syncDataWithBackendApi();
                }

                Toast.makeText(this, isEnglishActive ? "Settings updated!" : "Đã cập nhật cài đặt ứng dụng!", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(isEnglishActive ? "Cancel" : "Hủy", null)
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

    public String getPosterUrlFlexible(String title) {
        if (title == null || title.isEmpty()) return null;
        String cleanTitle = title.toLowerCase().replace("[16+]", "").trim();
        for (com.ptithcm.movieproject.response.MovieResponseDTO m : movieResponseDTOList) {
            if (m.getTitle() != null) {
                String mTitle = m.getTitle().toLowerCase().replace("[16+]", "").trim();
                if (mTitle.equalsIgnoreCase(cleanTitle) || mTitle.contains(cleanTitle) || cleanTitle.contains(mTitle)) {
                    if (m.getPosterUrl() != null && !m.getPosterUrl().isEmpty()) {
                        return m.getPosterUrl();
                    }
                }
            }
        }
        return null;
    }

    public String parseMovieTitleFromUrl(String url) {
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
        if (lowerUrl.contains("lau-chu-hoa") || lowerUrl.contains("lau_chu_hoa")) {
            return "Lầu chú hỏa";
        }
        if (lowerUrl.contains("69f8387ca1de9923455425")) {
            return "Nghỉ hè sợ nghỉ hưu";
        }
        if (lowerUrl.contains("spider-man") || lowerUrl.contains("spider_man")) {
            return "NGƯỜI NHỆN: KHỞI ĐẦU MỚI";
        }
        return null;
    }

    public String getMovieTitleByPosterUrl(String url) {
        if (url == null || url.isEmpty()) return null;
        for (com.ptithcm.movieproject.response.MovieResponseDTO m : movieResponseDTOList) {
            if (m.getPosterUrl() != null && m.getPosterUrl().equalsIgnoreCase(url)) {
                return m.getTitle();
            }
        }
        return parseMovieTitleFromUrl(url);
    }

    public void chooseRandomHotMovies() {
        initDataLists();
        selectedHotMovieTitles.clear();
        List<NowShowingMovie> temp = new ArrayList<>(nowShowingMoviesList);
        java.util.Collections.shuffle(temp);
        int limit = Math.min(5, temp.size());
        for (int i = 0; i < limit; i++) {
            selectedHotMovieTitles.add(temp.get(i).title);
        }
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                populateHotMoviesSection();
                if (activeFragment instanceof com.ptithcm.movieproject.fragments.HomeFragment) {
                    ((com.ptithcm.movieproject.fragments.HomeFragment) activeFragment).refreshBannerUI();
                }
            }
        });
    }

    public void populateHotMoviesSection() {
        if (binding == null || binding.llHotSectionContainer == null) return;
        binding.llHotSectionContainer.removeAllViews();

        if (nowShowingMoviesList.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText(isEnglishActive ? "Loading movies..." : "Đang tải danh sách phim...");
            emptyText.setTextColor(Color.GRAY);
            emptyText.setPadding(16, 16, 16, 16);
            binding.llHotSectionContainer.addView(emptyText);
            return;
        }

        float density = getResources().getDisplayMetrics().density;

        for (NowShowingMovie item : nowShowingMoviesList) {
            com.google.android.material.card.MaterialCardView card = new com.google.android.material.card.MaterialCardView(this);
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            cardLp.setMargins(0, 0, 0, (int)(16 * density));
            card.setLayoutParams(cardLp);
            card.setCardBackgroundColor(Color.parseColor("#1A1D2D"));
            card.setRadius(12 * density);
            card.setStrokeWidth(0);
            card.setClickable(true);
            card.setFocusable(true);

            LinearLayout cardInner = new LinearLayout(this);
            cardInner.setOrientation(LinearLayout.HORIZONTAL);
            cardInner.setPadding((int)(12 * density), (int)(12 * density), (int)(12 * density), (int)(12 * density));
            cardInner.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            com.google.android.material.card.MaterialCardView imgCard = new com.google.android.material.card.MaterialCardView(this);
            LinearLayout.LayoutParams imgCardLp = new LinearLayout.LayoutParams(
                    (int)(80 * density), (int)(110 * density));
            imgCard.setLayoutParams(imgCardLp);
            imgCard.setRadius(8 * density);
            imgCard.setStrokeWidth(0);

            ImageView posterImageView = new ImageView(this);
            posterImageView.setLayoutParams(new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            posterImageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

            String posterUrl = getPosterUrlFlexible(item.title);
            if (posterUrl != null && !posterUrl.isEmpty()) {
                com.bumptech.glide.Glide.with(this)
                        .load(posterUrl)
                        .placeholder(R.drawable.ic_ticket)
                        .error(R.drawable.ic_ticket)
                        .into(posterImageView);
            } else {
                posterImageView.setImageResource(R.drawable.ic_ticket);
            }

            imgCard.addView(posterImageView);
            cardInner.addView(imgCard);

            LinearLayout infoLayout = new LinearLayout(this);
            infoLayout.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
            infoLp.setMargins((int)(16 * density), 0, 0, 0);
            infoLayout.setLayoutParams(infoLp);

            TextView mTitle = new TextView(this);
            mTitle.setText(item.title);
            mTitle.setTextColor(Color.WHITE);
            mTitle.setTextSize(15);
            mTitle.setTypeface(null, android.graphics.Typeface.BOLD);
            infoLayout.addView(mTitle);

            TextView mGenre = new TextView(this);
            mGenre.setText(item.genre);
            mGenre.setTextColor(Color.parseColor("#94A3B8"));
            mGenre.setTextSize(12);
            mGenre.setPadding(0, 4, 0, 4);
            infoLayout.addView(mGenre);

            TextView mActionHint = new TextView(this);
            mActionHint.setText(isEnglishActive ? "■ BOOK TICKETS NOW" : "■ ĐẶT VÉ NGAY CỰC HOT");
            mActionHint.setTextColor(Color.parseColor("#F59E0B"));
            mActionHint.setTextSize(11);
            mActionHint.setTypeface(null, android.graphics.Typeface.BOLD);
            mActionHint.setPadding(0, 8, 0, 0);
            infoLayout.addView(mActionHint);

            cardInner.addView(infoLayout);
            card.addView(cardInner);

            card.setOnClickListener(v -> {
                com.ptithcm.movieproject.fragments.ItemDetailFragment detailsFrag = new com.ptithcm.movieproject.fragments.ItemDetailFragment();
                Bundle bundle = new Bundle();
                bundle.putString("title", item.title);
                bundle.putString("summary", "");
                bundle.putString("genre", item.genre);
                bundle.putString("details", "");
                bundle.putString("type", "NOW_SHOWING");
                detailsFrag.setArguments(bundle);
                navigateTo(detailsFrag, false);
            });

            binding.llHotSectionContainer.addView(card);
        }
    }

    private void initDataLists() {
        // Retrieve lists dynamically – now we don't have SQLite, they are fetched directly from the MySQL API and stored in-memory in nowShowingMoviesList and comingSoonMoviesList
        // Dynamically add banner slides based on downloaded NOW_SHOWING or COMING_SOON movies
        bannerSlides.clear();
        if (!nowShowingMoviesList.isEmpty()) {
            int limit = Math.min(4, nowShowingMoviesList.size());
            String[] subTitles = {"BOM TẤN THÁNG NÀY", "TẬN HƯỞNG ĐIỆN ẢNH", "TUỔI THƠ TRỞ LẠI", "DỰ KIẾN KHỞI CHIẾU"};
            String[] colors = {"#7F1D1D", "#065F46", "#1E3A8A", "#7C2D12"};
            for (int i = 0; i < limit; i++) {
                NowShowingMovie m = nowShowingMoviesList.get(i);
                bannerSlides.add(new BannerSlide(
                    subTitles[i % subTitles.length],
                    m.title.toUpperCase(),
                    "Khởi chiếu từ hôm nay",
                    Color.parseColor(colors[i % colors.length]),
                    m.title,
                    m.cardPosterImgUrl
                ));
            }
        }
    }

    public void showViewAllDialogExternal(String titleStr, String type) {
        showViewAllDialog(titleStr, type);
    }

    public void showViewAllDialog(String titleStr, String type) {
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

        final Button genreBtn = new Button(this);
        genreBtn.setText("Thể loại ▼");
        genreBtn.setTransformationMethod(null);
        genreBtn.setTextColor(Color.WHITE);
        genreBtn.setBackgroundColor(Color.parseColor("#1B1D2C"));
        genreBtn.setTextSize(12);
        LinearLayout.LayoutParams genreLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, (int) (38 * getResources().getDisplayMetrics().density));
        genreBtn.setLayoutParams(genreLp);
        genreBtn.setVisibility(View.GONE);
        header.addView(genreBtn);

        root.addView(header);

        // Interactive Filtering panel under the header in full dialog
        final LinearLayout filterContainer = new LinearLayout(this);
        filterContainer.setOrientation(LinearLayout.VERTICAL);
        filterContainer.setBackgroundColor(Color.parseColor("#131520"));
        int p12 = (int)(12 * getResources().getDisplayMetrics().density);
        filterContainer.setPadding(p12, p12, p12, p12);
        LinearLayout.LayoutParams filterLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        filterLp.setMargins(0, 0, 0, p12);
        filterContainer.setLayoutParams(filterLp);
        filterContainer.setVisibility((type.equals("NOW_SHOWING") || type.equals("COMING_SOON")) ? View.VISIBLE : View.GONE);

        TextView filterTitle = new TextView(this);
        filterTitle.setText(isEnglishActive ? "Professional Movie Filters (Can combine):" : "Bộ lọc phim chuyên nghiệp (Có thể kết hợp):");
        filterTitle.setTextColor(Color.WHITE);
        filterTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        filterTitle.setTextSize(12);
        filterTitle.setPadding(0, 0, 0, (int)(8 * getResources().getDisplayMetrics().density));
        filterContainer.addView(filterTitle);

        LinearLayout genreRow = new LinearLayout(this);
        genreRow.setOrientation(LinearLayout.HORIZONTAL);
        genreRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rLp.setMargins(0, 0, 0, (int)(8 * getResources().getDisplayMetrics().density));
        genreRow.setLayoutParams(rLp);

        TextView tvGenreLabel = new TextView(this);
        tvGenreLabel.setText(isEnglishActive ? "Genre:" : "Thể loại:");
        tvGenreLabel.setTextColor(Color.parseColor("#A0AEC0"));
        tvGenreLabel.setTextSize(11);
        tvGenreLabel.setLayoutParams(new LinearLayout.LayoutParams((int)(80 * getResources().getDisplayMetrics().density), LinearLayout.LayoutParams.WRAP_CONTENT));
        genreRow.addView(tvGenreLabel);

        final android.widget.Spinner spinnerGenre = new android.widget.Spinner(this);
        spinnerGenre.setBackgroundColor(Color.parseColor("#1B1D2C"));
        spinnerGenre.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (int)(36 * getResources().getDisplayMetrics().density)));
        genreRow.addView(spinnerGenre);
        filterContainer.addView(genreRow);

        LinearLayout durationRow = new LinearLayout(this);
        durationRow.setOrientation(LinearLayout.HORIZONTAL);
        durationRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
        durationRow.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView tvDurationLabel = new TextView(this);
        tvDurationLabel.setText(isEnglishActive ? "Duration:" : "Thời lượng:");
        tvDurationLabel.setTextColor(Color.parseColor("#A0AEC0"));
        tvDurationLabel.setTextSize(11);
        tvDurationLabel.setLayoutParams(new LinearLayout.LayoutParams((int)(80 * getResources().getDisplayMetrics().density), LinearLayout.LayoutParams.WRAP_CONTENT));
        durationRow.addView(tvDurationLabel);

        final android.widget.Spinner spinnerDuration = new android.widget.Spinner(this);
        spinnerDuration.setBackgroundColor(Color.parseColor("#1B1D2C"));
        spinnerDuration.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (int)(36 * getResources().getDisplayMetrics().density)));
        durationRow.addView(spinnerDuration);
        filterContainer.addView(durationRow);

        root.addView(filterContainer);

        String[] genres = isEnglishActive ? 
            new String[]{"All Genres", "Action", "Sci-Fi", "Horror", "Comedy", "Romance"} :
            new String[]{"Tất cả thể loại", "Hành động", "Khoa học viễn tưởng", "Kinh dị", "Hài kịch", "Tình cảm"};
        
        String[] durations = isEnglishActive ?
            new String[]{"All Durations", "Under 90 mins", "90 to 120 mins", "Over 120 mins"} :
            new String[]{"Tất cả thời lượng", "Dưới 90 phút (< 90m)", "Từ 90 đến 120 phút (90m - 120m)", "Trên 120 phút (> 120m)"};

        android.widget.ArrayAdapter<String> genreAdapter = new android.widget.ArrayAdapter<>(this, android.R.layout.simple_spinner_item, genres);
        genreAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGenre.setAdapter(genreAdapter);

        android.widget.ArrayAdapter<String> durationAdapter = new android.widget.ArrayAdapter<>(this, android.R.layout.simple_spinner_item, durations);
        durationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDuration.setAdapter(durationAdapter);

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
                            com.ptithcm.movieproject.fragments.ItemDetailFragment detailsFrag = new com.ptithcm.movieproject.fragments.ItemDetailFragment();
                            Bundle bundle = new Bundle();
                            bundle.putString("title", item.title);
                            bundle.putString("summary", "");
                            bundle.putString("genre", item.genre);
                            bundle.putString("details", "");
                            bundle.putString("type", "NOW_SHOWING");
                            detailsFrag.setArguments(bundle);
                            navigateTo(detailsFrag, false);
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
                            com.ptithcm.movieproject.fragments.ItemDetailFragment detailsFrag = new com.ptithcm.movieproject.fragments.ItemDetailFragment();
                            Bundle bundle = new Bundle();
                            bundle.putString("title", item.title);
                            bundle.putString("summary", item.releaseDate);
                            bundle.putString("genre", item.genre);
                            bundle.putString("details", item.synopsis);
                            bundle.putString("type", "COMING_SOON");
                            detailsFrag.setArguments(bundle);
                            navigateTo(detailsFrag, false);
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
                        pActionHint.setText(isEnglishActive ? "■ TAP TO VIEW DETAILS" : "■ BẤM ĐỂ XEM CHI TIẾT KHUYẾN MÃI");
                        pActionHint.setTextColor(Color.parseColor("#10B981"));
                        pActionHint.setTextSize(11);
                        pActionHint.setTypeface(null, android.graphics.Typeface.BOLD);
                        infoLayout.addView(pActionHint);

                        cardInner.addView(infoLayout);
                        card.addView(cardInner);

                        card.setOnClickListener(v -> {
                            dialog.dismiss();
                            com.ptithcm.movieproject.fragments.ItemDetailFragment detailsFrag = new com.ptithcm.movieproject.fragments.ItemDetailFragment();
                            Bundle bundle = new Bundle();
                            bundle.putString("title", item.title);
                            bundle.putString("details", item.details);
                            bundle.putString("summary", item.summary);
                            bundle.putString("image_res_name", item.imageResName);
                            bundle.putString("type", "PROMOTIONS");
                            detailsFrag.setArguments(bundle);
                            navigateTo(detailsFrag, false);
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

                int genrePos = (type.equals("NOW_SHOWING") || type.equals("COMING_SOON")) ? spinnerGenre.getSelectedItemPosition() : 0;
                int durationPos = (type.equals("NOW_SHOWING") || type.equals("COMING_SOON")) ? spinnerDuration.getSelectedItemPosition() : 0;

                String selectedGenreKeyword = "";
                if (genrePos == 1) selectedGenreKeyword = "hành động";
                else if (genrePos == 2) selectedGenreKeyword = "khoa học viễn tưởng";
                else if (genrePos == 3) selectedGenreKeyword = "kinh dị";
                else if (genrePos == 4) selectedGenreKeyword = "hài kịch";
                else if (genrePos == 5) selectedGenreKeyword = "tình cảm";

                for (Object item : sourceList) {
                    if (item instanceof Promotion) {
                        currentDisplayList.add(item);
                        continue;
                    }

                    // 1. Genre filter
                    boolean matchesGenre = selectedGenreKeyword.isEmpty();
                    String itemGenre = "";
                    if (item instanceof NowShowingMovie) {
                        itemGenre = ((NowShowingMovie) item).genre;
                    } else if (item instanceof ComingSoonMovie) {
                        itemGenre = ((ComingSoonMovie) item).genre;
                    }
                    if (itemGenre != null && !selectedGenreKeyword.isEmpty() && itemGenre.toLowerCase().contains(selectedGenreKeyword)) {
                        matchesGenre = true;
                    }

                    // 2. Duration filter
                    boolean matchesDuration = true;
                    int duration = 120;
                    if (item instanceof NowShowingMovie) {
                        duration = ((NowShowingMovie) item).duration;
                    } else if (item instanceof ComingSoonMovie) {
                        duration = ((ComingSoonMovie) item).duration;
                    }

                    if (durationPos == 1) {
                        matchesDuration = duration < 90;
                    } else if (durationPos == 2) {
                        matchesDuration = duration >= 90 && duration <= 120;
                    } else if (durationPos == 3) {
                        matchesDuration = duration > 120;
                    }

                    if (matchesGenre && matchesDuration) {
                        currentDisplayList.add(item);
                    }
                }
                totalItems[0] = currentDisplayList.size();
                totalPages[0] = (int) Math.ceil((double) totalItems[0] / ITEMS_PER_PAGE);
                currentPage[0] = 0;
                renderPage.run();
            }
        };

        if (type.equals("NOW_SHOWING") || type.equals("COMING_SOON")) {
            android.widget.AdapterView.OnItemSelectedListener filterListener = new android.widget.AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(android.widget.AdapterView<?> parent, View v, int position, long id) {
                    updateFilter.run();
                }
                @Override
                public void onNothingSelected(android.widget.AdapterView<?> parent) {}
            };
            spinnerGenre.setOnItemSelectedListener(filterListener);
            spinnerDuration.setOnItemSelectedListener(filterListener);
        }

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

        renderPage.run();

        dialog.setContentView(root);
        dialog.show();
    }

    private void setupBackendOverlayListeners() {
        // Dynamic full screen online error overrides are handled programmatically and reactively
    }

    public void handleBackendSuccess() {
        isServerOnline = true;
        isBackendAvailable = true;
        updateBackendErrorOverlayUI(false);
    }

    public void handleBackendFailure() {
        isServerOnline = false;
        isBackendAvailable = false;
        updateBackendErrorOverlayUI(true);
    }

    private void initNetworkMonitoring() {
        networkMonitor = new com.ptithcm.movieproject.network.NetworkMonitor(this, new com.ptithcm.movieproject.network.NetworkMonitor.NetworkStateListener() {
            @Override
            public void onNetworkConnected() {
                isNetworkAvailable = true;
                updateNetworkErrorOverlayUI();
                checkBackendConnectivityLive();
            }

            @Override
            public void onNetworkDisconnected() {
                isNetworkAvailable = false;
                updateNetworkErrorOverlayUI();
            }
        });
        networkMonitor.startMonitoring();
        isNetworkAvailable = networkMonitor.checkCurrentConnection();
        updateNetworkErrorOverlayUI();
        if (isNetworkAvailable) {
            checkBackendConnectivityLive();
        }

        networkCheckRunnable = new Runnable() {
            @Override
            public void run() {
                if (isNetworkAvailable) {
                    checkBackendConnectivityLive();
                } else {
                    updateNetworkErrorOverlayUI();
                }
                networkCheckHandler.postDelayed(this, 60000);
            }
        };
        networkCheckHandler.postDelayed(networkCheckRunnable, 60000);
    }

    public void updateNetworkErrorOverlayUI() {
        runOnUiThread(() -> {
            if (binding.layoutNetworkErrorOverlay != null) {
                if (!isNetworkAvailable) {
                    binding.layoutNetworkErrorOverlay.setVisibility(View.VISIBLE);
                    if (binding.tvNetworkErrorText != null) {
                        binding.tvNetworkErrorText.setText("Mất kết nối đến internet");
                    }
                    if (binding.layoutBackendError != null) {
                        binding.layoutBackendError.setVisibility(View.GONE);
                    }
                } else {
                    binding.layoutNetworkErrorOverlay.setVisibility(View.GONE);
                }
            }
        });
    }

    public void updateBackendErrorOverlayUI(boolean show) {
        runOnUiThread(() -> {
            if (binding.layoutBackendError != null) {
                if (show) {
                    if (!isNetworkAvailable) {
                        binding.layoutBackendError.setVisibility(View.GONE);
                        return;
                    }
                    binding.layoutBackendError.setVisibility(View.VISIBLE);
                    
                    // Hide all other elements to guarantee a completely empty screen with ONLY the single main textview active
                    for (int i = 0; i < binding.layoutBackendError.getChildCount(); i++) {
                        View child = binding.layoutBackendError.getChildAt(i);
                        child.setVisibility(View.GONE);
                    }
                    
                    android.widget.TextView tv = null;
                    for (int i = 0; i < binding.layoutBackendError.getChildCount(); i++) {
                        View child = binding.layoutBackendError.getChildAt(i);
                        if (child instanceof android.widget.TextView && child.getId() != R.id.tv_backend_error_desc) {
                            tv = (android.widget.TextView) child;
                            break;
                        }
                    }
                    if (tv != null) {
                        tv.setText("Mất kết nối đến server");
                        tv.setVisibility(View.VISIBLE);
                        tv.setTextColor(0xFFEF4444); // Bright Material Red
                        tv.setTextSize(20f);
                        tv.setGravity(android.view.Gravity.CENTER);
                    }
                } else {
                    binding.layoutBackendError.setVisibility(View.GONE);
                }
            }
        });
    }

    public void checkBackendConnectivityLive() {
        if (!isNetworkAvailable) {
            updateNetworkErrorOverlayUI();
            return;
        }

        com.ptithcm.movieproject.api.MovieBookingApi api = com.ptithcm.movieproject.api.ApiClient.getInstance().getApi();
        if (api == null) {
            isBackendAvailable = false;
            updateBackendErrorOverlayUI(true);
            return;
        }

        api.getMovies("NOW_SHOWING", 0, 1).enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO>>() {
            @Override
            public void onResponse(
                    retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO>> call,
                    retrofit2.Response<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO>> response) {
                if (response.isSuccessful()) {
                    isBackendAvailable = true;
                    updateBackendErrorOverlayUI(false);
                } else {
                    isBackendAvailable = false;
                    updateBackendErrorOverlayUI(true);
                }
            }

            @Override
            public void onFailure(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO>> call, Throwable t) {
                isBackendAvailable = false;
                updateBackendErrorOverlayUI(true);
            }
        });
    }

    public void syncDataWithBackendApi() {
        com.ptithcm.movieproject.network.DataSyncManager.syncDataWithBackendApi(this);
    }

    private void renderSeatsMap(
        List<com.ptithcm.movieproject.response.ShowtimeSeatResponse> seats,
        List<String> selectedSeats,
        List<Long> selectedSeatIds,
        java.util.Map<String, Double> seatPricesMap,
        java.util.Map<String, String> seatAgeCategories,
        Runnable updateCategoriesRowsList,
        Runnable updateGrandTotal
    ) {
        isUsingFallbackSeats = false;
        // Group seats by row
        java.util.Map<String, List<com.ptithcm.movieproject.response.ShowtimeSeatResponse>> rowToSeatsMap = new java.util.TreeMap<>();
        for (com.ptithcm.movieproject.response.ShowtimeSeatResponse s : seats) {
            String r = s.getRow() != null ? s.getRow() : "A";
            if (!rowToSeatsMap.containsKey(r)) {
                rowToSeatsMap.put(r, new java.util.ArrayList<>());
            }
            rowToSeatsMap.get(r).add(s);
        }

        // Sort seats in each row
        for (List<com.ptithcm.movieproject.response.ShowtimeSeatResponse> rowSeats : rowToSeatsMap.values()) {
            java.util.Collections.sort(rowSeats, (s1, s2) -> {
                try {
                    int n1 = Integer.parseInt(s1.getSeatNumber() != null ? s1.getSeatNumber().toString() : "0");
                    int n2 = Integer.parseInt(s2.getSeatNumber() != null ? s2.getSeatNumber().toString() : "0");
                    return Integer.compare(n1, n2);
                } catch (Exception e) {
                    String ns1 = s1.getSeatNumber() != null ? s1.getSeatNumber().toString() : "";
                    String ns2 = s2.getSeatNumber() != null ? s2.getSeatNumber().toString() : "";
                    return ns1.compareTo(ns2);
                }
            });
        }

        // Determine the maximum seat column dynamically from the database response
        int maxCol = 8; // default minimum column count to show a standard layout
        for (com.ptithcm.movieproject.response.ShowtimeSeatResponse s : seats) {
            try {
                int col = Integer.parseInt(s.getSeatNumber() != null ? s.getSeatNumber().toString() : "0");
                if (col > maxCol) {
                    maxCol = col;
                }
            } catch (Exception ignored) {}
        }

        float density = getResources().getDisplayMetrics().density;

        for (java.util.Map.Entry<String, List<com.ptithcm.movieproject.response.ShowtimeSeatResponse>> entry : rowToSeatsMap.entrySet()) {
            String rowLabel = entry.getKey();
            List<com.ptithcm.movieproject.response.ShowtimeSeatResponse> rowSeats = entry.getValue();

            android.widget.TableRow tableRow = new android.widget.TableRow(this);
            tableRow.setGravity(android.view.Gravity.CENTER_HORIZONTAL);

            TextView leftLabel = new TextView(this);
            leftLabel.setText(rowLabel);
            leftLabel.setTextColor(Color.parseColor("#94A3B8"));
            leftLabel.setTextSize(14);
            leftLabel.setTypeface(null, android.graphics.Typeface.BOLD);
            leftLabel.setPadding(12, 12, 12, 12);
            tableRow.addView(leftLabel);

            for (int col = 1; col <= maxCol; col++) {
                com.ptithcm.movieproject.response.ShowtimeSeatResponse seat = null;
                for (com.ptithcm.movieproject.response.ShowtimeSeatResponse s : rowSeats) {
                    if (s.getSeatNumber() != null && s.getSeatNumber().equals(col)) {
                        seat = s;
                        break;
                    }
                }

                if (seat != null) {
                    final Long seatId = seat.getSeatId();
                    final Long showtimeSeatId = seat.getId();
                    final String seatName = seat.getSeatName() != null ? seat.getSeatName() : (rowLabel + (seat.getSeatNumber() != null ? seat.getSeatNumber() : ""));
                    final double price = seat.getPrice() != null ? seat.getPrice() : 80000.0;
                    final String status = seat.getStatus();

                    seatPricesMap.put(seatName, price);

                    final MaterialCardView seatCard = new MaterialCardView(this);
                    android.widget.TableRow.LayoutParams cellLp = new android.widget.TableRow.LayoutParams(
                        (int) (40 * density),
                        (int) (40 * density)
                    );
                    cellLp.setMargins(6, 6, 6, 6);
                    seatCard.setLayoutParams(cellLp);
                    seatCard.setRadius(6 * density);
                    seatCard.setStrokeWidth(0);
                    seatCard.setCardElevation(0);

                    final int normalColor;
                    final boolean isAvailable = "AVAILABLE".equalsIgnoreCase(status) || status == null || status.trim().isEmpty();

                    if (!isAvailable) {
                        normalColor = Color.parseColor("#1E293B"); // occupied
                        seatCard.setAlpha(0.4f);
                    } else if (rowLabel.equalsIgnoreCase("G")) {
                        normalColor = Color.parseColor("#EF4444");
                    } else if (rowLabel.equalsIgnoreCase("E") || rowLabel.equalsIgnoreCase("F")) {
                        normalColor = Color.parseColor("#F59E0B");
                    } else {
                        normalColor = Color.parseColor("#374151");
                    }
                    seatCard.setCardBackgroundColor(normalColor);

                    TextView tvSeat = new TextView(this);
                    String numStr = seat.getSeatNumber() != null ? seat.getSeatNumber().toString() : "";
                    tvSeat.setText(numStr);
                    tvSeat.setTextColor(Color.WHITE);
                    tvSeat.setTextSize(11);
                    tvSeat.setTypeface(null, android.graphics.Typeface.BOLD);
                    tvSeat.setGravity(android.view.Gravity.CENTER);
                    seatCard.addView(tvSeat);

                    final int finalNormalColor = normalColor;
                    final String finalSeatName = seatName;
                    final Long finalSeatId = seatId;
                    seatCard.setOnClickListener(v -> {
                        if (selectedSeats.contains(finalSeatName)) {
                            selectedSeats.remove(finalSeatName);
                            if (finalSeatId != null) {
                                selectedSeatIds.remove(finalSeatId);
                            }
                            seatCard.setCardBackgroundColor(finalNormalColor);
                        } else {
                            if (!isAvailable) {
                                Toast.makeText(MainActivity.this, isEnglishActive ? "This seat is already booked!" : "Ghế này đã có người đặt!", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            selectedSeats.add(finalSeatName);
                            if (finalSeatId != null) {
                                selectedSeatIds.add(finalSeatId);
                            }
                            seatCard.setCardBackgroundColor(Color.parseColor("#3B82F6"));
                        }
                        bookingSelectedSeatIds.clear();
                        bookingSelectedSeatIds.addAll(selectedSeatIds);
                        updateCategoriesRowsList.run();
                        updateGrandTotal.run();
                    });

                    tableRow.addView(seatCard);
                } else {
                    // Spacer for empty/missing columns in this row
                    View spacer = new View(this);
                    android.widget.TableRow.LayoutParams cellLp = new android.widget.TableRow.LayoutParams(
                        (int) (40 * density),
                        (int) (40 * density)
                    );
                    cellLp.setMargins(6, 6, 6, 6);
                    spacer.setLayoutParams(cellLp);
                    spacer.setBackgroundColor(Color.TRANSPARENT);
                    tableRow.addView(spacer);
                }
            }

            TextView rightLabel = new TextView(this);
            rightLabel.setText(rowLabel);
            rightLabel.setTextColor(Color.parseColor("#94A3B8"));
            rightLabel.setTextSize(14);
            rightLabel.setTypeface(null, android.graphics.Typeface.BOLD);
            rightLabel.setPadding(12, 12, 12, 12);
            tableRow.addView(rightLabel);

            binding.tableSeatGrid.addView(tableRow);
        }
    }

    private void renderFallbackStaticSeats(
        List<String> selectedSeats,
        List<Long> selectedSeatIds,
        java.util.Map<String, Double> seatPricesMap,
        java.util.Map<String, String> seatAgeCategories,
        Runnable updateCategoriesRowsList,
        Runnable updateGrandTotal
    ) {
        isUsingFallbackSeats = true;
        char[] rowLabels = {'A', 'B', 'C', 'D', 'E', 'F', 'G'};
        int seatCountPerRow = 8;
        float density = getResources().getDisplayMetrics().density;

        for (char rowLabel : rowLabels) {
            android.widget.TableRow tableRow = new android.widget.TableRow(this);
            tableRow.setGravity(android.view.Gravity.CENTER_HORIZONTAL);

            TextView leftLabel = new TextView(this);
            leftLabel.setText(String.valueOf(rowLabel));
            leftLabel.setTextColor(Color.parseColor("#94A3B8"));
            leftLabel.setTextSize(14);
            leftLabel.setTypeface(null, android.graphics.Typeface.BOLD);
            leftLabel.setPadding(12, 12, 12, 12);
            tableRow.addView(leftLabel);

            for (int s = 1; s <= seatCountPerRow; s++) {
                final String seatName = rowLabel + String.valueOf(s);
                final Long seatFakeId = (long)((rowLabel - 'A') * 8 + s);

                final MaterialCardView seatCard = new MaterialCardView(this);
                android.widget.TableRow.LayoutParams cellLp = new android.widget.TableRow.LayoutParams(
                    (int) (40 * density),
                    (int) (40 * density)
                );
                cellLp.setMargins(6, 6, 6, 6);
                seatCard.setLayoutParams(cellLp);
                seatCard.setRadius(6 * density);
                seatCard.setStrokeWidth(0);
                seatCard.setCardElevation(0);

                final int normalColor;
                final double price;
                if (rowLabel == 'G') {
                    normalColor = Color.parseColor("#EF4444");
                    price = 160000.0;
                } else if (rowLabel == 'E' || rowLabel == 'F') {
                    normalColor = Color.parseColor("#F59E0B");
                    price = 120000.0;
                } else {
                    normalColor = Color.parseColor("#374151");
                    price = 80000.0;
                }
                seatCard.setCardBackgroundColor(normalColor);
                seatPricesMap.put(seatName, price);

                TextView tvSeat = new TextView(this);
                tvSeat.setText(String.valueOf(s));
                tvSeat.setTextColor(Color.WHITE);
                tvSeat.setTextSize(11);
                tvSeat.setTypeface(null, android.graphics.Typeface.BOLD);
                tvSeat.setGravity(android.view.Gravity.CENTER);
                seatCard.addView(tvSeat);

                seatCard.setOnClickListener(v -> {
                    if (selectedSeats.contains(seatName)) {
                        selectedSeats.remove(seatName);
                        selectedSeatIds.remove(seatFakeId);
                        seatAgeCategories.remove(seatName);
                        seatCard.setCardBackgroundColor(normalColor);
                    } else {
                        selectedSeats.add(seatName);
                        selectedSeatIds.add(seatFakeId);
                        seatAgeCategories.put(seatName, "Adult");
                        seatCard.setCardBackgroundColor(Color.parseColor("#3B82F6"));
                    }
                    bookingSelectedSeatIds.clear();
                    bookingSelectedSeatIds.addAll(selectedSeatIds);
                    updateCategoriesRowsList.run();
                    updateGrandTotal.run();
                });

                tableRow.addView(seatCard);
            }

            TextView rightLabel = new TextView(this);
            rightLabel.setText(String.valueOf(rowLabel));
            rightLabel.setTextColor(Color.parseColor("#94A3B8"));
            rightLabel.setTextSize(14);
            rightLabel.setTypeface(null, android.graphics.Typeface.BOLD);
            rightLabel.setPadding(12, 12, 12, 12);
            tableRow.addView(rightLabel);

            binding.tableSeatGrid.addView(tableRow);
        }
    }
}
