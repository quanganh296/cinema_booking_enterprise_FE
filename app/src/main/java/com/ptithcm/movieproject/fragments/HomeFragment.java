package com.ptithcm.movieproject.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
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
import com.ptithcm.movieproject.databinding.FragmentHomeBinding;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private int currentBannerIndex = 0;

    private final android.os.Handler bannerHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable bannerRunnable = new Runnable() {
        @Override
        public void run() {
            showNextBannerSlide();
            bannerHandler.postDelayed(this, 10000); // 10 seconds auto slider
        }
    };

    public HomeFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.setVisibility(View.VISIBLE);
        MainActivity activity = (MainActivity) getActivity();
        if (activity == null) return;

        // Apply locale strings
        applyLanguage(activity.isEnglishActive);

        // Load static elements and hot movies list
        loadStaticMoviePosters(activity);
        populateHotMoviesSection(activity);

        // Bind clicks & search filters
        setupListeners(activity);
        
        // Start slider banner
        displayBannerSlide(activity, 0);
        startBannerAutoSlide();
    }

    private void applyLanguage(boolean isEnglish) {
        binding.etHomeSearch.setHint(isEnglish ? "Search movies by title or genre..." : "Tìm kiếm phim theo tên hoặc thể loại...");
        binding.tvSectionNowShowing.setText(isEnglish ? "Now Showing" : "Phim đang chiếu");
        binding.tvSectionComingSoon.setText(isEnglish ? "Coming Soon" : "Phim sắp chiếu");
        binding.tvSectionPromotions.setText(isEnglish ? "Offers & Promotions" : "Ưu đãi/ Khuyến mãi");
        binding.btnViewAllNowShowing.setText(isEnglish ? "View all →" : "Xem tất cả →");
        binding.btnViewAllComingSoon.setText(isEnglish ? "View all →" : "Xem tất cả →");
        binding.btnViewAllPromotions.setText(isEnglish ? "View all →" : "Xem tất cả →");
    }

    private void setupListeners(MainActivity activity) {
        // Search bar watcher
        binding.etHomeSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performLiveSearch(activity, s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Banner prev/next buttons
        binding.btnBannerPrev.setOnClickListener(v -> {
            showPrevBannerSlide();
            startBannerAutoSlide();
        });
        binding.btnBannerNext.setOnClickListener(v -> {
            showNextBannerSlide();
            startBannerAutoSlide();
        });

        // Banner click opens details or booking
        binding.cardBigBanner.setOnClickListener(v -> {
            if (!activity.bannerSlides.isEmpty() && currentBannerIndex >= 0 && currentBannerIndex < activity.bannerSlides.size()) {
                MainActivity.BannerSlide slide = activity.bannerSlides.get(currentBannerIndex);
                String posterUrl = activity.getPosterUrlFlexible(slide.movieTitleToBook);
                String matchedTitle = activity.parseMovieTitleFromUrl(posterUrl);
                if (matchedTitle == null) {
                    matchedTitle = activity.getMovieTitleByPosterUrl(posterUrl);
                }
                if (matchedTitle == null) {
                    matchedTitle = slide.movieTitleToBook;
                }
                
                boolean isComingSoon = false;
                MainActivity.ComingSoonMovie csMovie = null;
                for (MainActivity.ComingSoonMovie cs : activity.comingSoonMoviesList) {
                    if (cs.title.equalsIgnoreCase(matchedTitle) || 
                        cs.title.toLowerCase().contains(matchedTitle.toLowerCase()) || 
                        matchedTitle.toLowerCase().contains(cs.title.toLowerCase())) {
                        isComingSoon = true;
                        csMovie = cs;
                        break;
                    }
                }
                
                if (isComingSoon && csMovie != null) {
                    showComingSoonDialog(activity, csMovie.title, csMovie.releaseDate, csMovie.synopsis);
                } else {
                    showShowtimeSelectionFragment(activity, matchedTitle);
                }
            }
        });

        binding.cardBigBanner.setOnTouchListener(new OnSwipeTouchListener(getContext()) {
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

        // Dots clicks
        View.OnClickListener dotClick = v -> startBannerAutoSlide();
        binding.bannerDot0.setOnClickListener(v -> { animateBannerTransition(0); startBannerAutoSlide(); });
        binding.bannerDot1.setOnClickListener(v -> { animateBannerTransition(1); startBannerAutoSlide(); });
        binding.bannerDot2.setOnClickListener(v -> { animateBannerTransition(2); startBannerAutoSlide(); });
        binding.bannerDot3.setOnClickListener(v -> { animateBannerTransition(3); startBannerAutoSlide(); });

        // Movie lists booking clicks
        binding.btnBookM1.setOnClickListener(v -> showShowtimeSelectionFragment(activity, "Phí Phông: Quỷ Mẫu Rừng Thiêng"));
        binding.btnBookM3.setOnClickListener(v -> showShowtimeSelectionFragment(activity, "Ma Xó"));
        binding.btnBookM4.setOnClickListener(v -> showShowtimeSelectionFragment(activity, "Your Name"));
        binding.btnBookM5.setOnClickListener(v -> showShowtimeSelectionFragment(activity, "Phim Điện Ảnh Doraemon: Nobita và Lâu Đài Dưới Đáy Biển"));

        // Coming soon card clicks
        binding.btnBookSc1.setOnClickListener(v -> {
            MainActivity.ComingSoonMovie item = activity.comingSoonMoviesList.get(0);
            showComingSoonDialog(activity, item.title, item.releaseDate, item.synopsis);
        });
        binding.btnBookSc2.setOnClickListener(v -> {
            MainActivity.ComingSoonMovie item = activity.comingSoonMoviesList.get(1);
            showComingSoonDialog(activity, item.title, item.releaseDate, item.synopsis);
        });
        binding.btnBookSc3.setOnClickListener(v -> {
            MainActivity.ComingSoonMovie item = activity.comingSoonMoviesList.size() > 2 ? activity.comingSoonMoviesList.get(2) : null;
            if (item != null) {
                showComingSoonDialog(activity, item.title, item.releaseDate, item.synopsis);
            } else {
                showComingSoonDialog(activity, "Chàng Mèo Mang Mũ", "15/07/2026", "Tác phẩm 3D sống động về chú mèo mang nón sọc đỏ trắng kỳ diệu.");
            }
        });
        binding.btnBookSc4.setOnClickListener(v -> {
            MainActivity.ComingSoonMovie item = activity.comingSoonMoviesList.size() > 3 ? activity.comingSoonMoviesList.get(3) : null;
            if (item != null) {
                showComingSoonDialog(activity, item.title, item.releaseDate, item.synopsis);
            } else {
                showComingSoonDialog(activity, "Cô Bé Ponyo dòng 4K", "15/12/2026", "Bản rực rỡ nâng cấp chất lượng cao 4K của kiệt tác hoạt hình Ghibli Ponyo.");
            }
        });

        // Promo card clicks
        binding.btnPromo1.setOnClickListener(v -> showPromoDialog(activity, activity.promotionsList.get(0)));
        binding.btnPromo2.setOnClickListener(v -> showPromoDialog(activity, activity.promotionsList.get(1)));
        binding.btnPromo3.setOnClickListener(v -> {
            MainActivity.Promotion item = activity.promotionsList.size() > 2 ? activity.promotionsList.get(2) : null;
            showPromoDialog(activity, item != null ? item : new MainActivity.Promotion("Thứ Hai Vui Vẻ - Đồng giá 50k", "Suất Chiếu 2D đồng giá 50k ngày thứ 2 hàng tuần.", "Suất Chiếu 2D đồng giá 50k ngày thứ 2 hàng tuần.", "screen2"));
        });
        binding.btnPromo4.setOnClickListener(v -> {
            MainActivity.Promotion item = activity.promotionsList.size() > 3 ? activity.promotionsList.get(3) : null;
            showPromoDialog(activity, item != null ? item : new MainActivity.Promotion("HSSV Đồng Giá 45k", "Ưu đãi tuyệt vời đồng giá vé 2D Standard 45k cho Học sinh - Sinh viên.", "Ưu đãi tuyệt vời đồng giá vé 2D Standard 45k cho Học sinh - Sinh viên.", "screen3"));
        });

        // View All click triggers
        binding.btnViewAllNowShowing.setOnClickListener(v -> showViewAllDialog(activity, activity.isEnglishActive ? "Now Showing" : "Phim đang chiếu", "NOW_SHOWING"));
        binding.btnViewAllComingSoon.setOnClickListener(v -> showViewAllDialog(activity, activity.isEnglishActive ? "Coming Soon" : "Phim sắp chiếu", "COMING_SOON"));
        binding.btnViewAllPromotions.setOnClickListener(v -> showViewAllDialog(activity, activity.isEnglishActive ? "Offers & Promotions" : "Ưu đãi/ Khuyến mãi", "PROMOTIONS"));
    }

    private void loadStaticMoviePosters(MainActivity activity) {
        String m3Url = activity.getPosterUrlFlexible("MA XÓ");
        if (m3Url != null && !m3Url.isEmpty()) {
            com.bumptech.glide.Glide.with(this).load(m3Url).placeholder(R.drawable.ic_ticket).error(R.drawable.ic_ticket).into(binding.imgBookM3);
        }
        String m1Url = activity.getPosterUrlFlexible("Phí Phông: Quỷ Mẫu Rừng Thiêng");
        if (m1Url != null && !m1Url.isEmpty()) {
            com.bumptech.glide.Glide.with(this).load(m1Url).placeholder(R.drawable.ic_ticket).error(R.drawable.ic_ticket).into(binding.imgBookM1);
        }
        String m4Url = activity.getPosterUrlFlexible("Your Name");
        if (m4Url != null && !m4Url.isEmpty()) {
            com.bumptech.glide.Glide.with(this).load(m4Url).placeholder(R.drawable.ic_ticket).error(R.drawable.ic_ticket).into(binding.imgBookM4);
        }
        String m5Url = activity.getPosterUrlFlexible("Phim Điện Ảnh Doraemon: Nobita và Lâu Đài Dưới Đáy Biển");
        if (m5Url != null && !m5Url.isEmpty()) {
            com.bumptech.glide.Glide.with(this).load(m5Url).placeholder(R.drawable.ic_ticket).error(R.drawable.ic_ticket).into(binding.imgBookM5);
        }
        
        String sc1Url = activity.getPosterUrlFlexible("CÂU CHUYỆN ĐỒ CHƠI 5");
        if (sc1Url != null && !sc1Url.isEmpty()) {
            com.bumptech.glide.Glide.with(this).load(sc1Url).placeholder(R.drawable.ic_ticket).error(R.drawable.ic_ticket).into(binding.imgBookSc1);
        }
        String sc2Url = activity.getPosterUrlFlexible("MINIONS & QUÁI VẬT");
        if (sc2Url != null && !sc2Url.isEmpty()) {
            com.bumptech.glide.Glide.with(this).load(sc2Url).placeholder(R.drawable.ic_ticket).error(R.drawable.ic_ticket).into(binding.imgBookSc2);
        }
        String sc3Url = activity.getPosterUrlFlexible("CHÀNG MÈO MANG MŨ");
        if (sc3Url != null && !sc3Url.isEmpty()) {
            com.bumptech.glide.Glide.with(this).load(sc3Url).placeholder(R.drawable.ic_ticket).error(R.drawable.ic_ticket).into(binding.imgBookSc3);
        }
        String sc4Url = activity.getPosterUrlFlexible("CÔ BÉ PONYO");
        if (sc4Url != null && !sc4Url.isEmpty()) {
            com.bumptech.glide.Glide.with(this).load(sc4Url).placeholder(R.drawable.ic_ticket).error(R.drawable.ic_ticket).into(binding.imgBookSc4);
        }
    }

    private void populateHotMoviesSection(MainActivity activity) {
        binding.llHotSectionContainer.removeAllViews();
        float density = getResources().getDisplayMetrics().density;

        for (String movieTitle : activity.selectedHotMovieTitles) {
            MainActivity.NowShowingMovie movie = null;
            for (MainActivity.NowShowingMovie m : activity.nowShowingMoviesList) {
                if (m.title.equalsIgnoreCase(movieTitle)) {
                    movie = m;
                    break;
                }
            }
            if (movie == null) continue;

            com.google.android.material.card.MaterialCardView card = new com.google.android.material.card.MaterialCardView(getContext());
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

            FrameLayout frame = new FrameLayout(getContext());
            frame.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ));

            ImageView imgPoster = new ImageView(getContext());
            imgPoster.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ));
            imgPoster.setScaleType(ImageView.ScaleType.CENTER_CROP);

            String posterUrl = activity.getPosterUrlFlexible(movie.title);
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

            View overlay = new View(getContext());
            overlay.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ));
            overlay.setBackgroundColor(Color.parseColor("#B3000000"));
            frame.addView(overlay);

            LinearLayout textContainer = new LinearLayout(getContext());
            textContainer.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ));
            textContainer.setOrientation(LinearLayout.VERTICAL);
            textContainer.setGravity(android.view.Gravity.CENTER);
            textContainer.setPadding((int)(16 * density), (int)(12 * density), (int)(16 * density), (int)(12 * density));

            TextView tvGenre = new TextView(getContext());
            tvGenre.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            String genreText = (movie.genre != null) ? movie.genre.toUpperCase() : "PHIM HOT";
            tvGenre.setText(genreText);
            tvGenre.setTextColor(Color.parseColor("#EF4444"));
            tvGenre.setTextSize(13);
            tvGenre.setTypeface(null, android.graphics.Typeface.BOLD);
            textContainer.addView(tvGenre);

            TextView tvTitle = new TextView(getContext());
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

            TextView tvSub = new TextView(getContext());
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            subLp.setMargins(0, (int)(6 * density), 0, 0);
            tvSub.setLayoutParams(subLp);
            tvSub.setText("ĐẶT VÉ SUẤT CHIẾU NGAY");
            tvSub.setTextColor(Color.parseColor("#94A3B8"));
            tvSub.setTextSize(11);
            textContainer.addView(tvSub);

            frame.addView(textContainer);
            card.addView(frame);

            final String finalMovieTitle = movie.title;
            card.setOnClickListener(v -> showShowtimeSelectionFragment(activity, finalMovieTitle));

            binding.llHotSectionContainer.addView(card);
        }
    }

    private void performLiveSearch(MainActivity activity, String query) {
        if (query.isEmpty()) {
            binding.layoutSearchResults.setVisibility(View.GONE);
            return;
        }

        binding.layoutSearchResultsList.removeAllViews();
        binding.layoutSearchResults.setVisibility(View.VISIBLE);

        List<MainActivity.SearchableMovie> list = new ArrayList<>();
        if (activity.movieDbHelper != null) {
            java.util.List<MainActivity.NowShowingMovie> showing = activity.movieDbHelper.getAllNowShowing();
            for (MainActivity.NowShowingMovie m : showing) {
                list.add(new MainActivity.SearchableMovie(m.title, m.genre));
            }
            java.util.List<MainActivity.ComingSoonMovie> coming = activity.movieDbHelper.getAllComingSoon();
            for (MainActivity.ComingSoonMovie m : coming) {
                list.add(new MainActivity.SearchableMovie(m.title, m.genre));
            }
        } else {
            list.add(new MainActivity.SearchableMovie("Ma Xó", "Kinh dị, Thần thoại"));
            list.add(new MainActivity.SearchableMovie("Phí Phông: Quỷ Mẫu Rừng Thiêng", "Kinh dị, Giật gân"));
        }

        String lowerQuery = query.toLowerCase();

        for (final MainActivity.SearchableMovie movie : list) {
            if (movie.title.toLowerCase().contains(lowerQuery) || movie.genre.toLowerCase().contains(lowerQuery)) {
                LinearLayout row = new LinearLayout(getContext());
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                row.setPadding(8, 12, 8, 12);
                
                LinearLayout textCol = new LinearLayout(getContext());
                textCol.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
                textCol.setLayoutParams(textLp);
                
                TextView titleTv = new TextView(getContext());
                titleTv.setText(movie.title);
                titleTv.setTextColor(Color.WHITE);
                titleTv.setTextSize(14);
                titleTv.setTypeface(null, android.graphics.Typeface.BOLD);
                textCol.addView(titleTv);
                
                TextView genreTv = new TextView(getContext());
                genreTv.setText(movie.genre);
                genreTv.setTextColor(Color.parseColor("#A0AEC0"));
                genreTv.setTextSize(12);
                genreTv.setPadding(0, 4, 0, 0);
                textCol.addView(genreTv);
                
                row.addView(textCol);
                
                Button bookBtn = new Button(getContext());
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
                for (MainActivity.ComingSoonMovie cs : activity.comingSoonMoviesList) {
                    if (cs.title.equalsIgnoreCase(movie.title)) {
                        isComingSoon = true;
                        releaseDate = cs.releaseDate;
                        synopsis = cs.synopsis;
                        break;
                    }
                }
                
                final boolean fComingSoon = isComingSoon;
                final String fReleaseDate = releaseDate;
                final String fSynopsis = synopsis;

                if (fComingSoon) {
                    bookBtn.setText("SẮP CHIẾU");
                    bookBtn.setBackgroundColor(Color.parseColor("#4A5568"));
                    bookBtn.setOnClickListener(v -> {
                        showComingSoonDialog(activity, movie.title, fReleaseDate != null ? fReleaseDate : "Sắp khởi chiếu", fSynopsis);
                    });
                } else {
                    bookBtn.setOnClickListener(v -> {
                        binding.etHomeSearch.setText("");
                        binding.layoutSearchResults.setVisibility(View.GONE);
                        showShowtimeSelectionFragment(activity, movie.title);
                    });
                }
                
                row.addView(bookBtn);
                binding.layoutSearchResultsList.addView(row);
            }
        }
    }

    private void showComingSoonDialog(MainActivity activity, String title, String releaseDate, String synopsis) {
        ItemDetailFragment detailsFragment = new ItemDetailFragment();
        Bundle bundle = new Bundle();
        bundle.putString("title", title);
        bundle.putString("release_date", releaseDate);
        bundle.putString("synopsis", synopsis);
        bundle.putString("type", "COMING_SOON");
        detailsFragment.setArguments(bundle);
        activity.navigateTo(detailsFragment, false);
    }

    private void showPromoDialog(MainActivity activity, MainActivity.Promotion promo) {
        ItemDetailFragment detailsFragment = new ItemDetailFragment();
        Bundle bundle = new Bundle();
        bundle.putString("title", promo.title);
        bundle.putString("details", promo.details);
        bundle.putString("summary", promo.summary);
        bundle.putString("image_res_name", promo.imageResName);
        bundle.putString("type", "PROMOTIONS");
        detailsFragment.setArguments(bundle);
        activity.navigateTo(detailsFragment, false);
    }

    private void showShowtimeSelectionFragment(MainActivity activity, String movieTitle) {
        ShowtimeSelectionFragment showtimeFrag = new ShowtimeSelectionFragment();
        Bundle bundle = new Bundle();
        bundle.putString("movie_title", movieTitle);
        showtimeFrag.setArguments(bundle);
        activity.navigateTo(showtimeFrag, false);
    }

    private void showViewAllDialog(MainActivity activity, String titleStr, String type) {
        activity.showViewAllDialogExternal(titleStr, type);
    }

    private void startBannerAutoSlide() {
        stopBannerAutoSlide();
        bannerHandler.postDelayed(bannerRunnable, 10000);
    }

    private void stopBannerAutoSlide() {
        bannerHandler.removeCallbacks(bannerRunnable);
    }

    private void showNextBannerSlide() {
        MainActivity activity = (MainActivity) getActivity();
        if (activity == null || activity.bannerSlides.isEmpty()) return;
        int nextIndex = (currentBannerIndex + 1) % activity.bannerSlides.size();
        animateBannerTransition(nextIndex);
    }

    private void showPrevBannerSlide() {
        MainActivity activity = (MainActivity) getActivity();
        if (activity == null || activity.bannerSlides.isEmpty()) return;
        int prevIndex = (currentBannerIndex - 1 + activity.bannerSlides.size()) % activity.bannerSlides.size();
        animateBannerTransition(prevIndex);
    }

    private void displayBannerSlide(MainActivity activity, int index) {
        if (activity.bannerSlides.isEmpty() || index < 0 || index >= activity.bannerSlides.size()) return;
        currentBannerIndex = index;
        MainActivity.BannerSlide slide = activity.bannerSlides.get(index);

        String posterUrl = activity.getPosterUrlFlexible(slide.movieTitleToBook);
        String matchedTitle = activity.parseMovieTitleFromUrl(posterUrl);
        if (matchedTitle == null) {
            matchedTitle = activity.getMovieTitleByPosterUrl(posterUrl);
        }
        if (matchedTitle == null) {
            matchedTitle = slide.movieTitleToBook;
        }

        String matchedGenre = slide.subTitle;
        String matchedDateInfo = slide.dateInfo;
        
        for (MainActivity.NowShowingMovie m : activity.nowShowingMoviesList) {
            if (m.title.equalsIgnoreCase(matchedTitle)) {
                matchedGenre = "ĐANG CHIẾU • " + m.genre;
                matchedDateInfo = "ĐANG KHỞI CHIẾU TOÀN QUỐC";
                break;
            }
        }
        for (MainActivity.ComingSoonMovie m : activity.comingSoonMoviesList) {
            if (m.title.equalsIgnoreCase(matchedTitle)) {
                matchedGenre = "SẮP CHIẾU • " + m.genre;
                matchedDateInfo = "SẮP KHỞI CHIẾU: " + m.releaseDate;
                break;
            }
        }

        binding.tvBannerTitle.setText(matchedTitle.toUpperCase());
        binding.tvBannerSubTitle.setText(matchedGenre.toUpperCase());
        binding.tvBannerDateInfoLabel.setText(matchedDateInfo.toUpperCase());

        binding.imgBannerSubBg.setBackgroundColor(slide.colorBg);
        if (posterUrl != null && !posterUrl.isEmpty()) {
            com.bumptech.glide.Glide.with(this)
                .load(posterUrl)
                .centerCrop()
                .into(binding.imgBannerSubBg);
        } else {
            binding.imgBannerSubBg.setImageResource(R.drawable.ic_ncc_logo);
        }

        updateBannerIndicator(index);
    }

    private void animateBannerTransition(final int targetIndex) {
        MainActivity activity = (MainActivity) getActivity();
        if (activity == null || binding == null) return;
        final View card = binding.cardBigBanner;
        
        card.animate()
            .scaleX(0.96f)
            .scaleY(0.96f)
            .alpha(0.6f)
            .setDuration(80)
            .setInterpolator(new android.view.animation.AccelerateInterpolator())
            .withEndAction(() -> {
                displayBannerSlide(activity, targetIndex);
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

    private void updateBannerIndicator(int index) {
        java.util.List<View> dotsList = new java.util.ArrayList<>();
        dotsList.add(binding.bannerDot0);
        dotsList.add(binding.bannerDot1);
        dotsList.add(binding.bannerDot2);
        dotsList.add(binding.bannerDot3);

        for (int i = 0; i < dotsList.size(); i++) {
            View dot = dotsList.get(i);
            if (i == index) {
                dot.setBackgroundColor(Color.parseColor("#F59E0B"));
                ViewGroup.LayoutParams lp = dot.getLayoutParams();
                if (lp != null) {
                    lp.width = (int) (10 * getResources().getDisplayMetrics().density);
                    lp.height = (int) (10 * getResources().getDisplayMetrics().density);
                    dot.setLayoutParams(lp);
                }
            } else {
                dot.setBackgroundColor(Color.parseColor("#4A5568"));
                ViewGroup.LayoutParams lp = dot.getLayoutParams();
                if (lp != null) {
                    lp.width = (int) (6 * getResources().getDisplayMetrics().density);
                    lp.height = (int) (6 * getResources().getDisplayMetrics().density);
                    dot.setLayoutParams(lp);
                }
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        startBannerAutoSlide();
    }

    @Override
    public void onPause() {
        super.onPause();
        stopBannerAutoSlide();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        stopBannerAutoSlide();
        binding = null;
    }

    // Touch Swipe detector helper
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
}
