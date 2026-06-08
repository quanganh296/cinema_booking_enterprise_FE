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
import com.google.android.material.card.MaterialCardView;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    // Member models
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

    public static class SearchableMovie {
        public String title;
        public String genre;
        public SearchableMovie(String title, String genre) {
            this.title = title;
            this.genre = genre;
        }
    }

    // Sessions and Lists
    public final List<BannerSlide> bannerSlides = new ArrayList<>();
    public int currentBannerIndex = 0;
    public User currentUser = null;
    public final List<User> mockUsers = new ArrayList<>();
    public final List<Ticket> bookedTickets = new ArrayList<>();
    public final List<NowShowingMovie> nowShowingMoviesList = new ArrayList<>();
    public final List<ComingSoonMovie> comingSoonMoviesList = new ArrayList<>();
    public final List<Promotion> promotionsList = new ArrayList<>();
    public final List<String> selectedHotMovieTitles = new ArrayList<>();
    public final List<Cinema> cinemasList = new ArrayList<>();
    public com.ptithcm.movieproject.storage.MovieDatabaseHelper movieDbHelper;
    public boolean isBookingPending = false;
    public ActivityMainBinding binding;
    public boolean isEnglishActive = false;

    // State parameters
    public Fragment activeFragment = null;
    public Fragment loginRedirectFragment = null;
    public String bookingMovieTitle = "";
    public String bookingShowtime = "";

    private final android.os.Handler ticketPruneHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable ticketPruneRunnable = new Runnable() {
        @Override
        public void run() {
            checkAndPruneExpiredTickets();
            ticketPruneHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize user database with mock or saved user references
        loadMockUsersFromPrefs();

        // Initialize lists & database
        initDataLists();
        initializeCinemasList();
        chooseRandomHotMovies();
        loadBookedTicketsFromPrefs();

        // Register Action Listeners for bottom navigation bar and drawer menu
        setupNavigationListeners();

        // Default screen state mapping
        currentUser = null;
        loadUserData();
        applyLanguage();
        startTicketsPruning();

        // Navigate to Home initially
        navigateTo(new HomeFragment(), true);
        updateBottomNavigationFocus(binding.navBtnHome);
    }

    @Override
    protected void onDestroy() {
        stopTicketsPruning();
        super.onDestroy();
    }

    private void setupNavigationListeners() {
        // --- Bottom Tab Bar bindings ---
        binding.navBtnHome.setOnClickListener(v -> {
            navigateTo(new HomeFragment(), true);
            updateBottomNavigationFocus(binding.navBtnHome);
        });
        binding.navBtnPlaces.setOnClickListener(v -> {
            navigateTo(new CinemasFragment(), true);
            updateBottomNavigationFocus(binding.navBtnPlaces);
        });
        binding.navBtnTickets.setOnClickListener(v -> {
            if (currentUser == null) {
                loginRedirectFragment = new TicketsFragment();
                navigateTo(new com.ptithcm.movieproject.fragments.LoginFragment(), true);
                updateBottomNavigationFocus(binding.navBtnTickets);
            } else {
                navigateTo(new TicketsFragment(), true);
                updateBottomNavigationFocus(binding.navBtnTickets);
            }
        });
        binding.navBtnProfile.setOnClickListener(v -> {
            if (currentUser == null) {
                loginRedirectFragment = new ProfileFragment();
                navigateTo(new com.ptithcm.movieproject.fragments.LoginFragment(), true);
                updateBottomNavigationFocus(binding.navBtnProfile);
            } else {
                navigateTo(new ProfileFragment(), true);
                updateBottomNavigationFocus(binding.navBtnProfile);
            }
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
            if (currentUser == null) {
                loginRedirectFragment = new ProfileFragment();
                navigateTo(new com.ptithcm.movieproject.fragments.LoginFragment(), true);
                updateBottomNavigationFocus(binding.navBtnProfile);
            } else {
                navigateTo(new ProfileFragment(), true);
                updateBottomNavigationFocus(binding.navBtnProfile);
            }
        });
        binding.menuBookingHistory.setOnClickListener(v -> {
            binding.layoutCustomDrawer.setVisibility(View.GONE);
            if (currentUser == null) {
                loginRedirectFragment = new TicketsFragment();
                navigateTo(new com.ptithcm.movieproject.fragments.LoginFragment(), true);
                updateBottomNavigationFocus(binding.navBtnTickets);
            } else {
                navigateTo(new TicketsFragment(), true);
                updateBottomNavigationFocus(binding.navBtnTickets);
            }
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

    public void navigateTo(Fragment fragment, boolean showShell) {
        activeFragment = fragment;
        binding.brandingBar.setVisibility(showShell ? View.VISIBLE : View.GONE);
        binding.bottomNavPanel.setVisibility(showShell ? View.VISIBLE : View.GONE);

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commitAllowingStateLoss();
    }

    public void updateBottomNavigationFocus(View activeNavBtn) {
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

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public List<User> getMockUsers() {
        return mockUsers;
    }

    public List<Ticket> getBookedTickets() {
        return bookedTickets;
    }

    public void addBookedTicket(Ticket t) {
        bookedTickets.add(t);
    }

    public List<Cinema> getCinemasList() {
        return cinemasList;
    }

    public com.ptithcm.movieproject.storage.MovieDatabaseHelper getMovieDbHelper() {
        return movieDbHelper;
    }

    public void initializeCinemasList() {
        if (cinemasList.isEmpty()) {
            cinemasList.add(new Cinema(
                "CinePass Landmark 81",
                "Tầng B1, TTTM Vincom Landmark 81, 772 Điện Biên Phủ, Phường 22, Bình Thạnh, TP. Hồ Chí Minh",
                "08:30 - Midnight",
                "1900 1234",
                "#1E3A8A"
            ));
            cinemasList.add(new Cinema(
                "CinePass Vincom Đồng Khởi",
                "Tầng 3, TTTM Vincom Center Đồng Khởi, 72 Lê Thánh Tôn, Bến Nghé, Quận 1, TP. Hồ Chí Minh",
                "09:00 - 23:30",
                "1900 5678",
                "#7C2D12"
            ));
            cinemasList.add(new Cinema(
                "CinePass Mipec Tây Sơn",
                "Tầng 5, TTTM Mipec Tower, 229 Tây Sơn, Ngã Tư Sở, Đống Đa, Hà Nội",
                "08:00 - 23:00",
                "1900 9999",
                "#065F46"
            ));
        }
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

    public void saveBookedTicketsToPrefs() {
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
                    if (movieDbHelper != null) {
                        movieDbHelper.deleteTicket(t.orderCode);
                    }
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

    public String getPosterUrlFlexible(String title) {
        if (movieDbHelper == null) return null;
        String url = movieDbHelper.getResolvedUrlByTitle(title);
        if (url != null && !url.isEmpty()) return url;
        
        String origUrl = movieDbHelper.getOriginalUrlByTitle(title);
        if (origUrl != null && !origUrl.isEmpty() && (origUrl.endsWith(".jpg") || origUrl.endsWith(".png") || origUrl.contains("vcdn.cloud") || origUrl.contains("/cache/"))) {
            return origUrl;
        }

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
        return null;
    }

    public String getMovieTitleByPosterUrl(String url) {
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

    private void initDataLists() {
        if (movieDbHelper == null) {
            movieDbHelper = new com.ptithcm.movieproject.storage.MovieDatabaseHelper(this);
        }

        movieDbHelper.clearAllMovies();
        android.database.sqlite.SQLiteDatabase db = movieDbHelper.getWritableDatabase();
        
        // NOW SHOWING (11 movies)
        movieDbHelper.insertOrUpdateMovie(
            "Ma Xó", 
            "Kinh dị, Thần thoại", 
            "T18", 
            "Trong cái nghèo cùng cực và nỗi sợ mất con sau một lần sảy thai, cuộc sống của vợ chồng Phú và Thảo (đang mang thai) trở nên tăm tối hơn bao giờ hết khi bà Thuận (mẹ Phú) qua đời vì không có tiền chữa bệnh. Giữa lúc tuyệt vọng, Thảo nghe lời bà Tánh – một người hàng xóm làm nghề cúng – quyết định thực hiện nghi thức thỉnh “vong cô hồn” về làm ma xó để trấn giữ ngôi nhà và bảo vệ thai nhi. Khi thực thể trong xó nhà bắt đầu \"đòi nợ\", Thảo mới bàng hoàng nhận ra: thứ cô rước về để bảo vệ gia đình, thực chất là một cơn ác mộng không có đường lui.\n\nXem thêm tại: https://www.galaxycine.vn/dat-ve/ma-xo/",
            "https://moveek.com/phim/ma-xo/",
            null,
            "NOW_SHOWING"
        );
        movieDbHelper.insertOrUpdateMovie(
            "Phí Phông: Quỷ Mẫu Rừng Thiêng",
            "Kinh dị, Giật gân",
            "T18",
            "Chuyện phim theo chân hai anh em Còn (Kiều Minh Tuấn) và Dương (Đoàn Minh Anh) - hai pháp sự tập sự lên núi cứu người mẹ đang bị lời nguyền “Phí Phông” đánh gục. Cùng lúc đó, trong bản sâu cũng xảy ra nhiều cái chết ghê rợn. Mọi nghi ngờ đổ dồn về hai mẹ con Mon (Diệp Bảo Ngọc) và Lua (Nina Nutthacha Padovan), những người mang đặc tính y hệt “Phí Phông”: xinh đẹp, làn da trắng và chỉ di truyền từ mẹ sang con. Thế nhưng, vẫn còn những bí mật động trời bị chôn vùi trong chốn rừng thiêng nước độc, cuốn hai anh em Còn và Dương vào cuộc truy lùng “Phí Phông” không hồi kết.\n\nXem thêm tại: https://www.galaxycine.vn/phim/phi-phong-quy-mau-rung-thieng/",
            "https://moveek.com/phim/phi-phong-quy-mau-rung-thieng/",
            null,
            "NOW_SHOWING"
        );
        movieDbHelper.insertOrUpdateMovie(
            "Quỷ nhập tràng 2",
            "Kinh dị, Hài hước",
            "T18",
            "Tiếp nối câu chuyện kinh hoàng từ phần đầu, bộ phim theo chân Phong — một thanh niên vô tình bị hồn ma nhập vào người sau chuyến thăm nghĩa địa vùng ven đô. Lần này, vong hồn mạnh hơn, ranh mãnh hơn và nguy hiểm hơn gấp bội. Gia đình Phong tìm đến thầy pháp nổi tiếng nhưng nghi lễ trục xuất lại vô tình mở ra cánh cổng dẫn đến thế giới âm phần. Xen giữa những pha kinh dị rợn người là những tình huống dở khóc dở cười khi hồn ma cố gắng thích nghi với cuộc sống hiện đại. Bộ phim khai thác sâu hơn về nguồn gốc của lời nguyền và hé lộ bí ẩn chưa từng được tiết lộ trong phần trước.",
            "https://moveek.com/phim/quy-nhap-trang-2/",
            null,
            "NOW_SHOWING"
        );
        movieDbHelper.insertOrUpdateMovie(
            "Phim Điện Ảnh Doraemon: Nobita và Lâu Đài Dưới Đáy Biển",
            "Hoạt hình, Phiêu lưu, Gia đình",
            "P",
            "Bản làm mới hoành tráng của tác phẩm kinh điển được hàng triệu khán giả yêu mến. Nhóm bạn Nobita, Doraemon, Shizuka, Suneo và Jaian bắt đầu hành trình phiêu lưu xuống đáy đại dương sâu thẳm sau khi phát hiện tín hiệu bí ẩn phát ra từ lòng biển. Dưới đó, họ tìm thấy một vương quốc nguy nga tráng lệ với kiến trúc kỳ vĩ vượt xa trí tưởng tượng của con người. Thế nhưng, vương quốc này lại đang đứng trước nguy cơ diệt vong vì một hiểm họa rình rập từ bên trong. Nobita và những người bạn phải dùng hết tài trí cùng những bảo bối thần kỳ của Doraemon để cứu lấy nền văn minh dưới đáy biển khỏi sự sụp đổ.",
            "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/p/o/poster_doraemon_movie_2026_g_c.jpg",
            "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/p/o/poster_doraemon_movie_2026_g_c.jpg",
            "NOW_SHOWING"
        );
        movieDbHelper.insertOrUpdateMovie(
            "Ai thương ai mến",
            "Đồng tính, Tâm lý, Tình cảm",
            "T16",
            "Bộ phim tâm lý tình cảm sâu lắng kể về Minh — một chàng trai trẻ đang phải giấu kín tình cảm của mình trước áp lực của gia đình và xã hội. Cuộc sống của anh thay đổi hoàn toàn khi gặp Khoa, một nhiếp ảnh gia tự do với tâm hồn tự do và phóng khoáng. Giữa những khoảnh khắc chạm nhau tưởng như tình cờ, cả hai dần nhận ra rằng họ đang cùng nhau lấp đầy những khoảng trống mà bấy lâu nay không ai hiểu được. Phim khéo léo đặt câu hỏi về định nghĩa của tình yêu, sự dũng cảm khi sống thật với chính mình và cái giá của hạnh phúc trong một xã hội đầy định kiến.",
            "https://moveek.com/phim/ai-thuong-ai-men/",
            null,
            "NOW_SHOWING"
        );
        movieDbHelper.insertOrUpdateMovie(
            "Trùm sò",
            "Hài hước, Gia đình",
            "P",
            "Sò — biệt danh của một tay chợ trời nổi tiếng khắp vùng với tài buôn bán và... chặt chém không ai bằng. Mọi chuyện bắt đầu rối tung khi Sò vô tình nhận một kiện hàng không rõ nguồn gốc chứa bên trong thứ mà cả băng đảng lẫn cảnh sát đều đang truy tìm ráo riết. Từ đó, cuộc sống yên bình của anh chài này trở thành chuỗi ngày chạy trốn đầy hài hước và éo le. Phim pha trộn khéo léo giữa yếu tố hành động và hài hước dân gian đặc trưng, mang đến những tràng cười sảng khoái xen lẫn những tình huống căng thẳng không kém phần hấp dẫn.",
            "https://moveek.com/phim/trum-so/",
            null,
            "NOW_SHOWING"
        );
        movieDbHelper.insertOrUpdateMovie(
            "Thỏ ơi",
            "Hoạt hình, Hài hước",
            "P",
            "Bạch Thỏ — chú thỏ trắng tinh nghịch sống trong khu rừng màu sắc rực rỡ cùng những người bạn thú vị — một ngày nọ phát hiện ra con đường dẫn đến Vùng Đất Bị Lãng Quên, nơi những giấc mơ của mọi loài vật bị cất giữ. Hành trình tìm lại giấc mơ của mình đưa Bạch Thỏ qua nhiều thử thách hài hước và cảm động. Dọc đường, chú kết bạn với Nhím Gai khó tính, Cáo Cửu ranh mãnh và Rùa Già chậm chạp nhưng đầy khôn ngoan. Bộ phim hoạt hình sống động dành cho cả gia đình với thông điệp ý nghĩa về tình bạn, lòng dũng cảm và giá trị của ước mơ.",
            "https://cdn.moveek.com/storage/media/cache/tall/69856f050d648746621289.jpg",
            "https://cdn.moveek.com/storage/media/cache/tall/69856f050d648746621289.jpg",
            "NOW_SHOWING"
        );
        movieDbHelper.insertOrUpdateMovie(
            "MICHAEL",
            "Tiểu sử, Âm nhạc",
            "T13",
            "Tác phẩm điện ảnh tiểu sử quy mô lớn tái hiện toàn bộ cuộc đời đầy thăng trầm của Michael Jackson — ông vua nhạc Pop vĩ đại nhất mọi thời đại. Từ tuổi thơ bị bao phủ bởi bóng tối của người cha khắc nghiệt, những ngày tháng tỏa sáng rực rỡ cùng The Jackson 5, cho đến hành trình chinh phục thế giới đơn độc với những album huyền thoại như Thriller và Bad. Bộ phim không né tránh những mảng tối trong cuộc đời ông — những tranh cãi, những vụ kiện và nỗi cô đơn của một thiên tài bị cả thế giới soi xét. Đây là câu chuyện về một con người, một huyền thoại và di sản âm nhạc bất tử mà ông để lại cho nhân loại.",
            "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/m/v/mvn_badonesheet_700x1000.jpg",
            "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/m/v/mvn_badonesheet_700x1000.jpg",
            "NOW_SHOWING"
        );
        movieDbHelper.insertOrUpdateMovie(
            "Your Name",
            "Hoạt hình, Lãng mạn, Viễn tưởng",
            "P",
            "Mitsuha — một cô gái sống ở thị trấn nhỏ miền núi — luôn mơ ước được sống ở thành phố Tokyo tấp nập. Taki — một chàng trai Tokyo — cũng thỉnh thoảng mơ thấy mình sống cuộc đời của một cô gái ở vùng quê yên tĩnh. Kỳ lạ thay, đây không phải giấc mơ bình thường — họ đang thực sự hoán đổi cơ thể cho nhau theo những buổi sáng ngẫu nhiên. Khi cả hai nhận ra điều đang xảy ra và bắt đầu để lại tin nhắn cho nhau, sợi dây kết nối vô hình dần hình thành. Nhưng khi Taki cố tìm Mitsuha trong thực tế, anh phát hiện ra sự thật choáng váng thay đổi mọi thứ. Một tác phẩm hoạt hình Nhật Bản lay động trái tim hàng triệu người trên toàn thế giới.",
            "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/image/c5f0a1eff4c394a251036189ccddaacd/y/o/your_name_localized_adaptation_social_470_x_700.jpg",
            "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/image/c5f0a1eff4c394a251036189ccddaacd/y/o/your_name_localized_adaptation_social_470_x_700.jpg",
            "NOW_SHOWING"
        );
        movieDbHelper.insertOrUpdateMovie(
            "THE AMAZING DIGITAL CIRCUS: HỒI KẾT",
            "Hoạt hình, Viễn tưởng",
            "P",
            "Pomni — một cô gái trẻ — đột nhiên tỉnh dậy trong một gánh xiếc kỹ thuật số kỳ ảo mà không nhớ gì về bản thân hay cách mình đến đây. Xung quanh cô là những nhân vật kỳ dị đã bị mắc kẹt ở đây từ lâu, dần mất đi ký ức về thế giới thực. Kẻ cai quản xiếc — Caine, AI hình chú hề đầy bí ẩn — tuyên bố không có lối thoát. Nhưng khi những sự kiện kỳ lạ bắt đầu xảy ra và cấu trúc của thế giới số bắt đầu lung lay, Pomni nhận ra có thể tồn tại một sự thật mà Caine đã giấu kín từ đầu. Phần cuối của series hiện tượng được hàng chục triệu người theo dõi trên toàn cầu.",
            "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/t/h/the_amazing_digital_circus_poster_vn.jpg",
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
            "Woody, Buzz Lightyear và những người bạn đồ chơi thân quen trở lại trong hành trình xúc động và hồi hộp nhất từ trước đến nay. Bonnie — cô chủ nhỏ — ngày càng lớn lên và thế giới công nghệ số bắt đầu thu hút sự chú ý của cô bé nhiều hơn những món đồ chơi truyền thống. Khi một trợ lý AI thông minh xuất hiện và dần chiếm lấy vị trí trong trái tim Bonnie, Woody phải đặt câu hỏi về ý nghĩa của sự tồn tại và tình yêu thương thực sự là gì. Phần thứ năm của series hoạt hình kinh điển hứa hẹn sẽ vừa mang đến tiếng cười vừa khiến khán giả rơi nước mắt — như những người bạn cũ gặp lại nhau sau bao năm xa cách.",
            "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/p/o/poster_cau_chuyen_do_choi_5_.jpg",
            "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/p/o/poster_cau_chuyen_do_choi_5_.jpg",
            "COMING_SOON"
        );
        movieDbHelper.insertOrUpdateMovie(
            "MINIONS & QUÁI VẬT",
            "Hoạt hình, Hài hước, Gia đình",
            "10/07/2026",
            "Những sinh vật da vàng tinh nghịch Minions vô tình đánh thức một con quái vật cổ đại khổng lồ đang ngủ say bên dưới lâu đài của Gru. Thay vì hoảng sợ, họ quyết định nhận sinh vật này làm người bạn thân mới. Gru — lúc này đang bận rộn với các kế hoạch ác nhân vĩ đại khác — buộc phải tham gia vào hành trình rắc rối để giữ cho chú quái vật to xác nhưng vụng về này không phá hủy thế giới. Bộ phim hoạt hình bùng nổ những pha gây cười tinh nghịch đặc trưng của biệt đội Minions da vàng và những bài học ấm lòng về tình thân gia đình.",
            "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/m/n/mn3_henryposter_700x1000_vietnamese.jpg",
            "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/m/n/mn3_henryposter_700x1000_vietnamese.jpg",
            "COMING_SOON"
        );
        movieDbHelper.insertOrUpdateMovie(
            "CHÀNG MÈO MANG MŨ",
            "Hoạt hình, Hài hước, Viễn tưởng",
            "15/07/2026",
            "Tác phẩm 3D sống động về chú mèo mang nón sọc đỏ trắng kỳ diệu. Dựa trên kiệt tác của Dr. Seuss, câu chuyện bắt đầu vào một ngày mưa ảm đạm khi Sally và anh trai phải ở nhà một mình. Đột nhiên, chú Mèo Mang Mũ bước vào với những chiếc hộp phép thuật chứa đầy những trò chơi kỳ quái và hai sinh vật quậy phá Thing 1 và Thing 2. Thế giới trong nhà bị đảo lộn hoàn toàn thành một sân chơi ma thuật. Hai đứa trẻ phải làm thế nào để dọn dẹp đống hỗn độn khổng lồ này trước khi mẹ trở về nhà?",
            "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/t/h/the_cat_in_the_hat_vn_poster.jpg",
            "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/t/h/the_cat_in_the_hat_vn_poster.jpg",
            "COMING_SOON"
        );
        movieDbHelper.insertOrUpdateMovie(
            "CÔ BÉ PONYO",
            "Hoạt hình, Phiêu lưu, Kỳ ảo",
            "15/12/2026",
            "Bản nâng cấp chất lượng cao 4K của kiệt tác Ghibli Ponyo. Ponyo — cô bé cá vàng tinh nghịch, con gái của vua biển cả — vô tình bị mắc kẹt trong một chiếc lọ thủy tinh trôi dạt vào bờ biển Nhật Bản. Tại đây, cô được Sosuke — một cậu bé 5 tuổi sống trên vách đá ven biển — giải cứu và yêu thương chăm sóc. Mong muốn mãnh liệt được trở thành con người của Ponyo vô tình phá vỡ sự cân bằng tự nhiên, gây ra một trận bão biển khổng lồ đe dọa thị trấn. Sosuke và Ponyo phải vượt qua chặng hành trình kỳ diệu đầy sóng gió để chứng minh tình bạn thuần khiết của họ có thể cứu lấy cả thế giới.",
            "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/p/o/ponyo_physical_poster.jpg",
            "https://iguov8nhvyobj.vcdn.cloud/media/catalog/product/cache/1/thumbnail/190x260/2e2b8cd282892c71872b9e67d2cb5039/p/o/ponyo_physical_poster.jpg",
            "COMING_SOON"
        );

        // Retrieve lists for active sessions
        nowShowingMoviesList.clear();
        comingSoonMoviesList.clear();
        promotionsList.clear();

        nowShowingMoviesList.addAll(movieDbHelper.getAllNowShowing());
        comingSoonMoviesList.addAll(movieDbHelper.getAllComingSoon());

        // Initialize mock promotions
        promotionsList.add(new Promotion(
            "Giảm giá 30k vé 2D Standard",
            "Nhận ngay mã giảm trực tiếp 30,000đ khi thanh toán đơn hàng vé xem phim 2D Standard bất kỳ qua ví điện tử MoMo.",
            "■ Nhận ngay mã giảm trực tiếp 30,000đ khi thanh toán đơn hàng vé xem phim 2D Standard bất kỳ qua ví điện tử MoMo.\n■ Thời hạn áp dụng: Từ nay đến hết ngày 31/12/2026.\n■ Điều kiện: Mỗi tài khoản thành viên chỉ được áp dụng mã giảm một lần duy nhất trong suốt thời gian diễn ra chương trình khuyến mãi.",
            "ic_gift"
        ));
        promotionsList.add(new Promotion(
            "Mua 1 Vé Tặng 1 Bắp Ngọt",
            "Ưu đãi đặc quyền ngọt ngào cho thành viên: Tặng ngay 01 phần bắp ngọt giòn thơm khi đặt vé xem phim thành công.",
            "■ Ưu đãi đặc quyền ngọt ngào cho thành viên: Tặng ngay 01 phần bắp ngọt giòn thơm khi đặt vé xem phim thành công.\n■ Áp dụng: Tất cả các ngày trong tuần bao gồm cả các dịp Lễ Tết.\n■ Cách nhận quà: Đưa thông tin vé QR đã thanh toán thành công cho nhân viên quầy bỏng nước để nhận bắp ngay lập tức.",
            "ic_gift"
        ));
        promotionsList.add(new Promotion(
            "Thứ Hai Vui Vẻ - Đồng giá 50k",
            "Suất Chiếu 2D đồng giá 50k ngày thứ 2 hàng tuần.",
            "■ Suất Chiếu 2D đồng giá 50k ngày thứ 2 hàng tuần.\n■ Áp dụng cho mọi khách hàng xem phim vào các ngày thứ Hai.\n■ Không áp dụng đồng thời với các chương trình khuyến mãi khác.",
            "ic_gift"
        ));
        promotionsList.add(new Promotion(
            "HSSV Đồng Giá 45k",
            "Ưu đãi tuyệt vời đồng giá vé 2D Standard 45k cho Học sinh - Sinh viên.",
            "■ Ưu đãi tuyệt vời đồng giá vé 2D Standard 45k cho Học sinh - Sinh viên.\n■ Yêu cầu xuất trình thẻ Học sinh - Sinh viên chính chủ khi quét vé vào phòng chiếu.\n■ Áp dụng từ thứ Hai đến thứ Sáu hàng tuần.",
            "ic_gift"
        ));

        // Add banner slides
        bannerSlides.clear();
        bannerSlides.add(new BannerSlide("BOM TẤN THÁNG NÀY", "MA XÓ", "Khởi chiếu từ hôm nay", Color.parseColor("#7F1D1D"), "Ma Xó"));
        bannerSlides.add(new BannerSlide("TẬN HƯỞNG ĐIỆN ẢNH", "Phí Phông: Quỷ Mẫu Rừng Thiêng", "Suất chiếu sớm cực hot", Color.parseColor("#065F46"), "Phí Phông: Quỷ Mẫu Rừng Thiêng"));
        bannerSlides.add(new BannerSlide("TUỔI THƠ TRỞ LẠI", "Doraemon: Lâu Đài Dưới Đáy Biển", "Suất chiếu đặc biệt gia đình", Color.parseColor("#1E3A8A"), "Phim Điện Ảnh Doraemon: Nobita và Lâu Đài Dưới Đáy Biển"));
        bannerSlides.add(new BannerSlide("BOM TẤN SẮP CHIẾU", "CÂU CHUYỆN ĐỒ CHƠI 5", "Dự kiến ra mắt 20/06/2026", Color.parseColor("#7C2D12"), "CÂU CHUYỆN ĐỒ CHƠI 5"));
    }

    public void showViewAllDialogExternal(String titleStr, String type) {
        showViewAllDialog(titleStr, type);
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
                            com.ptithcm.movieproject.fragments.ShowtimeSelectionFragment showtimeFrag = new com.ptithcm.movieproject.fragments.ShowtimeSelectionFragment();
                            Bundle bundle = new Bundle();
                            bundle.putString("movie_title", item.title);
                            showtimeFrag.setArguments(bundle);
                            navigateTo(showtimeFrag, false);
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

        renderPage.run();

        dialog.setContentView(root);
        dialog.show();
    }
}
